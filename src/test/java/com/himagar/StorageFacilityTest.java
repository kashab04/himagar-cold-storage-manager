package com.himagar;

import com.himagar.model.PotatoLot;
import com.himagar.model.StoredCrop;
import com.himagar.model.VegetableLot;
import com.himagar.service.StorageFacility;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StorageFacilityTest {

    @TempDir
    Path tempDir;

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 10);

    private StorageFacility newFacility(double capacity) {
        return new StorageFacility(capacity, tempDir.resolve("data.csv"));
    }

    @Test
    void rentUsesTheRightRatePerCrop() {
        StoredCrop potato = new PotatoLot("B-101", "Rahim", "01711111111", 100, TODAY);
        StoredCrop onion = new VegetableLot("B-102", "Karim", "01822222222", 100, TODAY, "Onion");
        assertEquals(600.0, potato.getTotalRent(), 0.001);
        assertEquals(750.0, onion.getTotalRent(), 0.001);
        assertEquals("Onion", onion.cropLabel());
    }

    @Test
    void sacksRoundUp() {
        assertEquals(3, new PotatoLot("B-101", "Rahim", "01711111111", 101, TODAY).getSackCount());
        assertEquals(2, new PotatoLot("B-101", "Rahim", "01711111111", 100, TODAY).getSackCount());
    }

    @Test
    void invalidDataIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new PotatoLot("B-101", "Rahim", "01711111111", 0, TODAY));
        assertThrows(IllegalArgumentException.class,
                () -> new PotatoLot("B-101", " ", "01711111111", 10, TODAY));
        assertThrows(IllegalArgumentException.class,
                () -> new PotatoLot("B-101", "Rahim", "abc", 10, TODAY));
        assertThrows(IllegalArgumentException.class,
                () -> new VegetableLot("B-101", "Rahim", "01711111111", 10, TODAY, ""));
    }

    @Test
    void idsAreGeneratedInOrder() {
        StorageFacility f = newFacility(10_000);
        assertEquals("B-101", f.nextLotId());
        f.checkIn(new PotatoLot(f.nextLotId(), "Rahim", "01711111111", 100, TODAY));
        assertEquals("B-102", f.nextLotId());
    }

    @Test
    void capacityIsEnforced() {
        StorageFacility f = newFacility(1_000);
        f.checkIn(new PotatoLot("B-101", "Rahim", "01711111111", 800, TODAY));
        assertThrows(IllegalArgumentException.class,
                () -> f.checkIn(new PotatoLot("B-102", "Karim", "01822222222", 300, TODAY)));
        assertEquals(200, f.getFreeSpaceKg(), 0.001);
    }

    @Test
    void duplicateIdIsRejected() {
        StorageFacility f = newFacility(10_000);
        f.checkIn(new PotatoLot("B-101", "Rahim", "01711111111", 100, TODAY));
        assertThrows(IllegalArgumentException.class,
                () -> f.checkIn(new PotatoLot("b-101", "Karim", "01822222222", 100, TODAY)));
    }

    @Test
    void searchAndCheckOutWork() {
        StorageFacility f = newFacility(10_000);
        f.checkIn(new PotatoLot("B-101", "Rahim Mia", "01711111111", 100, TODAY));
        f.checkIn(new VegetableLot("B-102", "Karim", "01822222222", 50, TODAY, "Carrot"));

        assertEquals(1, f.search("rahim").size());
        assertEquals(1, f.search("carrot").size());
        assertEquals(2, f.search("").size());

        StoredCrop removed = f.checkOut("B-101");
        assertNotNull(removed);
        assertNull(f.checkOut("B-999"));
        assertEquals(1, f.getAllLots().size());
    }

    @Test
    void dataSurvivesRestartEvenWithCommasInNames() throws Exception {
        Path file = tempDir.resolve("data.csv");
        StorageFacility first = new StorageFacility(10_000, file);
        first.checkIn(new PotatoLot("B-101", "Rahim, Jr.", "01711111111", 120.5, TODAY));
        first.checkIn(new VegetableLot("B-102", "Karim \"Bhai\"", "01822222222", 60, TODAY, "Tomato"));

        StorageFacility second = new StorageFacility(10_000, file);
        List<StoredCrop> lots = second.getAllLots();
        assertEquals(2, lots.size());
        assertEquals("Rahim, Jr.", lots.get(0).getFarmerName());
        assertEquals("Karim \"Bhai\"", lots.get(1).getFarmerName());
        assertEquals("Tomato", lots.get(1).cropLabel());
        assertEquals(120.5 * 6 + 60 * 7.5, second.getTotalRentDue(), 0.001);
        assertEquals("B-103", second.nextLotId());

        // a broken line is skipped, not fatal
        Files.writeString(file, Files.readString(file) + "GARBAGE,line\n");
        StorageFacility third = new StorageFacility(10_000, file);
        assertEquals(2, third.getAllLots().size());
        assertEquals(1, third.getSkippedOnLoad());
    }
}
