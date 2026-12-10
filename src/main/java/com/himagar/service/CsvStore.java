package com.himagar.service;

import com.himagar.model.PotatoLot;
import com.himagar.model.StoredCrop;
import com.himagar.model.VegetableLot;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes crop lots to a CSV file.
 * Kept separate from StorageFacility so each class has one job.
 */
public class CsvStore {

    private static final String HEADER = "Type,LotID,Farmer,Phone,WeightKg,StoredOn,CropName";

    private final Path file;

    public CsvStore(Path file) {
        this.file = file;
    }

    public Path getFile() {
        return file;
    }

    /** Writes all lots. Writes to a temp file first, then swaps, so a crash cannot leave half a file. */
    public void save(List<StoredCrop> lots) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (StoredCrop lot : lots) {
            lines.add(String.join(",",
                    lot.typeCode(),
                    escape(lot.getLotId()),
                    escape(lot.getFarmerName()),
                    escape(lot.getPhone()),
                    String.valueOf(lot.getWeightKg()),
                    lot.getStoredOn().toString(),
                    escape(lot.extraDetail())));
        }
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save data to " + file, e);
        }
    }

    /** Loads all lots. Broken lines are skipped and counted instead of crashing the app. */
    public LoadResult load() {
        List<StoredCrop> lots = new ArrayList<>();
        int skipped = 0;
        if (!Files.exists(file)) {
            return new LoadResult(lots, 0);
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read data from " + file, e);
        }
        for (int i = 1; i < lines.size(); i++) { // line 0 is the header
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            try {
                lots.add(fromCells(parseLine(line)));
            } catch (RuntimeException badLine) {
                skipped++;
            }
        }
        return new LoadResult(lots, skipped);
    }

    // Uses polymorphism in reverse: the type code decides which subclass to build.
    private static StoredCrop fromCells(List<String> c) {
        if (c.size() < 7) {
            throw new IllegalArgumentException("Not enough columns");
        }
        double weight = Double.parseDouble(c.get(4));
        LocalDate date = LocalDate.parse(c.get(5));
        switch (c.get(0)) {
            case "POTATO":
                return new PotatoLot(c.get(1), c.get(2), c.get(3), weight, date);
            case "VEGETABLE":
                return new VegetableLot(c.get(1), c.get(2), c.get(3), weight, date, c.get(6));
            default:
                throw new IllegalArgumentException("Unknown type: " + c.get(0));
        }
    }

    static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /** Splits one CSV line, respecting "quoted, values". */
    static List<String> parseLine(String line) {
        List<String> cells = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cell.append('"');
                    i++;
                } else if (ch == '"') {
                    inQuotes = false;
                } else {
                    cell.append(ch);
                }
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == ',') {
                cells.add(cell.toString());
                cell.setLength(0);
            } else {
                cell.append(ch);
            }
        }
        cells.add(cell.toString());
        return cells;
    }

    /** What load() returns: the lots plus how many bad lines were skipped. */
    public static final class LoadResult {
        private final List<StoredCrop> lots;
        private final int skippedLines;

        LoadResult(List<StoredCrop> lots, int skippedLines) {
            this.lots = lots;
            this.skippedLines = skippedLines;
        }

        public List<StoredCrop> getLots()  { return lots; }
        public int getSkippedLines()       { return skippedLines; }
    }
}
