package com.himagar;

import com.himagar.exception.CapacityExceededException;
import com.himagar.exception.DuplicateLotException;
import com.himagar.exception.LotNotFoundException;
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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StorageFacilityTest {

    @TempDir
    Path tempDir;

    private static final LocalDate DAY = LocalDate.of(2026, 12, 10);

    private StorageFacility newFacility(double capacity) throws Exception {
        return new StorageFacility(capacity, tempDir.resolve("data.csv"));
    }

    @Test
    void rentUsesTheRightRatePerCrop() {
        StoredCrop potato = new PotatoLot("B-101", "Rahim", "01711111111", 100, DAY);
        StoredCrop onion = new VegetableLot("B-102", "Karim", "01822222222", 100, DAY, "Onion");
        assertEquals(600.0, potato.getTotalRent(), 0.001);
        assertEquals(750.0, onion.getTotalRent(), 0.001);
        assertEquals("750.00 BDT", onion.getFormattedRent()); // interface default method
        assertEquals("Onion", onion.cropLabel());
    }

    @Test
    void overloadedConstructorUsesToday() {
        assertEquals(LocalDate.now(), new PotatoLot("B-101", "Rahim", "01711111111", 10).getStoredOn());
    }

    @Test
    void sacksRoundUp() {
        assertEquals(3, new PotatoLot("B-101", "Rahim", "01711111111", 101, DAY).getSackCount());
        assertEquals(2, new PotatoLot("B-101", "Rahim", "01711111111", 100, DAY).getSackCount());
    }

    @Test
    void invalidDataIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new PotatoLot("B-101", "Rahim", "01711111111", 0, DAY));
        assertThrows(IllegalArgumentException.class, () -> new PotatoLot("B-101", " ", "01711111111", 10, DAY));
        assertThrows(IllegalArgumentException.class, () -> new PotatoLot("B-101", "Rahim", "abc", 10, DAY));
        assertThrows(IllegalArgumentException.class, () -> new VegetableLot("B-101", "Rahim", "01711111111", 10, DAY, ""));
    }

    @Test
    void equalsHashCodeAndCompareTo() {
        StoredCrop a = new PotatoLot("B-110", "Rahim", "01711111111", 10, DAY);
        StoredCrop b = new VegetableLot("b-110", "Karim", "01822222222", 20, DAY, "Onion");
        StoredCrop c = new PotatoLot("B-102", "Rahim", "01711111111", 10, DAY);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertTrue(c.compareTo(a) < 0); // 102 before 110 (number order, not text order)
    }

    @Test
    void idsAreGeneratedInOrder() throws Exception {
        StorageFacility f = newFacility(10_000);
        assertEquals("B-101", f.nextLotId());
        f.checkIn(new PotatoLot(f.nextLotId(), "Rahim", "01711111111", 100, DAY));
        assertEquals("B-102", f.nextLotId());
    }

    @Test
    void capacityIsEnforced() throws Exception {
        StorageFacility f = newFacility(1_000);
        f.checkIn(new PotatoLot("B-101", "Rahim", "01711111111", 800, DAY));
        CapacityExceededException ex = assertThrows(CapacityExceededException.class,
                () -> f.checkIn(new PotatoLot("B-102", "Karim", "01822222222", 300, DAY)));
        assertEquals(200, ex.getFreeKg(), 0.001);
        assertEquals(200, f.getFreeSpaceKg(), 0.001);
    }

    @Test
    void duplicateIdIsRejected() throws Exception {
        StorageFacility f = newFacility(10_000);
        f.checkIn(new PotatoLot("B-101", "Rahim", "01711111111", 100, DAY));
        assertThrows(DuplicateLotException.class,
                () -> f.checkIn(new PotatoLot("b-101", "Karim", "01822222222", 100, DAY)));
    }

    @Test
    void searchSortAndCheckOut() throws Exception {
        StorageFacility f = newFacility(10_000);
        f.checkIn(new PotatoLot("B-101", "Rahim Mia", "01711111111", 100, DAY));
        f.checkIn(new VegetableLot("B-102", "Karim", "01822222222", 500, DAY, "Carrot"));

        assertEquals(1, f.search("rahim").size());
        assertEquals(1, f.search("carrot").size());
        assertEquals("B-102", f.search("", StoredCrop.BY_RENT_DESC).get(0).getLotId());
        assertEquals("B-102", f.search("", StoredCrop.BY_FARMER).get(0).getLotId());

        assertEquals("B-101", f.checkOut("B-101").getLotId());
        assertThrows(LotNotFoundException.class, () -> f.checkOut("B-999"));
        assertEquals(1, f.getLotCount());
    }

    @Test
    void reportsGroupByCrop() throws Exception {
        StorageFacility f = newFacility(10_000);
        f.checkIn(new PotatoLot("B-101", "Rahim", "01711111111", 100, DAY));
        f.checkIn(new PotatoLot("B-102", "Karim", "01822222222", 200, DAY));
        f.checkIn(new VegetableLot("B-103", "Nur", "01933333333", 40, DAY, "Onion"));
        Map<String, Double> rent = f.getRentByCrop();
        assertEquals(1800.0, rent.get("Potato (Alu)"), 0.001);
        assertEquals(300.0, rent.get("Onion"), 0.001);
    }

    @Test
    void dataSurvivesRestartEvenWithCommasInNames() throws Exception {
        Path file = tempDir.resolve("data.csv");
        StorageFacility first = new StorageFacility(10_000, file);
        first.checkIn(new PotatoLot("B-101", "Rahim, Jr.", "01711111111", 120.5, DAY));
        first.checkIn(new VegetableLot("B-102", "Karim \"Bhai\"", "01822222222", 60, DAY, "Tomato"));

        StorageFacility second = new StorageFacility(10_000, file);
        List<StoredCrop> lots = second.getAllLots();
        assertEquals(2, lots.size());
        assertEquals("Rahim, Jr.", lots.get(0).getFarmerName());
        assertEquals("Karim \"Bhai\"", lots.get(1).getFarmerName());
        assertEquals("Tomato", lots.get(1).cropLabel());
        assertEquals(120.5 * 6 + 60 * 7.5, second.getTotalRentDue(), 0.001);
        assertEquals("B-103", second.nextLotId());

        Files.writeString(file, Files.readString(file) + "GARBAGE,line\n");
        StorageFacility third = new StorageFacility(10_000, file);
        assertEquals(2, third.getAllLots().size());
        assertEquals(1, third.getSkippedOnLoad());
    }
}
