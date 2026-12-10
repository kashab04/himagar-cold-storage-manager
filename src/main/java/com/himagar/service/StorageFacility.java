package com.himagar.service;

import com.himagar.model.StoredCrop;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * The cold storage itself: keeps every lot, checks capacity, searches,
 * and saves to CSV after each change.
 *
 * POLYMORPHISM in action: one List<StoredCrop> holds PotatoLot and VegetableLot
 * together, and getTotalRent() picks the right rate for each at runtime.
 */
public class StorageFacility {

    public static final double DEFAULT_CAPACITY_KG = 10_000.0;
    private static final String ID_PREFIX = "B-";
    private static final int FIRST_ID_NUMBER = 101;

    private final List<StoredCrop> lots = new ArrayList<>();
    private final double capacityKg;
    private final CsvStore store;
    private final int skippedOnLoad;

    /** Default setup: 10,000 kg, data in <home>/HimagarManager/himagar_data.csv */
    public StorageFacility() {
        this(DEFAULT_CAPACITY_KG, defaultDataFile());
    }

    public StorageFacility(double capacityKg, Path dataFile) {
        if (capacityKg <= 0) {
            throw new IllegalArgumentException("Capacity must be more than 0 kg.");
        }
        this.capacityKg = capacityKg;
        this.store = new CsvStore(dataFile);
        CsvStore.LoadResult result = store.load();
        this.lots.addAll(result.getLots());
        this.skippedOnLoad = result.getSkippedLines();
    }

    public static Path defaultDataFile() {
        return Paths.get(System.getProperty("user.home"), "HimagarManager", "himagar_data.csv");
    }

    /** Adds a lot. Throws IllegalArgumentException with a friendly message if it can't. */
    public void checkIn(StoredCrop lot) {
        if (lot == null) {
            throw new IllegalArgumentException("Nothing to store.");
        }
        if (findById(lot.getLotId()) != null) {
            throw new IllegalArgumentException("Lot ID " + lot.getLotId() + " is already in storage.");
        }
        if (lot.getWeightKg() > getFreeSpaceKg()) {
            throw new IllegalArgumentException(String.format(Locale.US,
                    "Not enough space. Free: %,.2f kg, needed: %,.2f kg.",
                    getFreeSpaceKg(), lot.getWeightKg()));
        }
        lots.add(lot);
        try {
            store.save(lots);
        } catch (RuntimeException e) {
            lots.remove(lots.size() - 1); // undo, so memory matches the file
            throw e;
        }
    }

    /** Removes and returns a lot, or returns null if the ID is not found. */
    public StoredCrop checkOut(String lotId) {
        StoredCrop lot = findById(lotId);
        if (lot == null) {
            return null;
        }
        int index = lots.indexOf(lot);
        lots.remove(index);
        try {
            store.save(lots);
        } catch (RuntimeException e) {
            lots.add(index, lot); // undo
            throw e;
        }
        return lot;
    }

    public StoredCrop findById(String lotId) {
        if (lotId == null) {
            return null;
        }
        for (StoredCrop lot : lots) {
            if (lot.getLotId().equalsIgnoreCase(lotId.trim())) {
                return lot;
            }
        }
        return null;
    }

    /** Case-insensitive search by farmer name, lot ID, phone or crop. Empty text returns everything. */
    public List<StoredCrop> search(String text) {
        String q = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        List<StoredCrop> found = new ArrayList<>();
        for (StoredCrop lot : lots) {
            if (q.isEmpty()
                    || lot.getFarmerName().toLowerCase(Locale.ROOT).contains(q)
                    || lot.getLotId().toLowerCase(Locale.ROOT).contains(q)
                    || lot.getPhone().contains(q)
                    || lot.cropLabel().toLowerCase(Locale.ROOT).contains(q)) {
                found.add(lot);
            }
        }
        return found;
    }

    /** Next free ID: B-101, B-102, ... (one more than the highest used). */
    public String nextLotId() {
        int highest = FIRST_ID_NUMBER - 1;
        for (StoredCrop lot : lots) {
            String id = lot.getLotId().toUpperCase(Locale.ROOT);
            if (id.startsWith(ID_PREFIX)) {
                try {
                    highest = Math.max(highest, Integer.parseInt(id.substring(ID_PREFIX.length())));
                } catch (NumberFormatException ignored) {
                    // a custom ID that is not a number, skip it
                }
            }
        }
        return ID_PREFIX + (highest + 1);
    }

    public List<StoredCrop> getAllLots() {
        return Collections.unmodifiableList(new ArrayList<>(lots));
    }

    public double getUsedKg() {
        double total = 0;
        for (StoredCrop lot : lots) {
            total += lot.getWeightKg();
        }
        return total;
    }

    public double getFreeSpaceKg() {
        return Math.max(0, capacityKg - getUsedKg());
    }

    public double getCapacityKg() {
        return capacityKg;
    }

    public double getTotalRentDue() {
        double total = 0;
        for (StoredCrop lot : lots) {
            total += lot.getTotalRent(); // polymorphic call
        }
        return total;
    }

    public Path getDataFile() {
        return store.getFile();
    }

    public int getSkippedOnLoad() {
        return skippedOnLoad;
    }
}
