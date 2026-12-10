package com.himagar.model;

import java.time.LocalDate;

/**
 * Abstract parent of every crop lot kept in the cold storage (himagar).
 *
 * ABSTRACTION  : rentPerKg() and cropLabel() are abstract, so each crop type
 *                must decide its own price and display name.
 * ENCAPSULATION: all fields are private + final, and the constructor rejects
 *                bad data, so an invalid lot can never exist.
 */
public abstract class StoredCrop {

    /** One standard sack (bosta) holds about 50 kg. */
    public static final double KG_PER_SACK = 50.0;

    private final String lotId;
    private final String farmerName;
    private final String phone;
    private final double weightKg;
    private final LocalDate storedOn;

    protected StoredCrop(String lotId, String farmerName, String phone, double weightKg, LocalDate storedOn) {
        this.lotId = requireText(lotId, "Lot ID");
        this.farmerName = requireText(farmerName, "Farmer name");
        this.phone = requireText(phone, "Phone number");
        if (!this.phone.matches("[0-9+\\- ]{6,20}")) {
            throw new IllegalArgumentException("Phone number can contain only digits, +, - and spaces.");
        }
        if (Double.isNaN(weightKg) || weightKg <= 0) {
            throw new IllegalArgumentException("Weight must be more than 0 kg.");
        }
        if (storedOn == null) {
            throw new IllegalArgumentException("Storage date is required.");
        }
        this.weightKg = weightKg;
        this.storedOn = storedOn;
    }

    /** Trims text and throws if it is empty. Used by subclasses too. */
    protected static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    // ----- getters (read-only access) -----
    public String getLotId()       { return lotId; }
    public String getFarmerName()  { return farmerName; }
    public String getPhone()       { return phone; }
    public double getWeightKg()    { return weightKg; }
    public LocalDate getStoredOn() { return storedOn; }

    /** Number of 50 kg sacks, rounded up. */
    public int getSackCount() {
        return (int) Math.ceil(weightKg / KG_PER_SACK);
    }

    /** Total rent = weight x rate. Same formula for all, rate comes from the subclass. */
    public double getTotalRent() {
        return weightKg * rentPerKg();
    }

    // ----- abstract parts (each subclass fills these in) -----
    public abstract double rentPerKg();

    public abstract String cropLabel();

    /** Short code written to the CSV file so we know which class to rebuild. */
    public abstract String typeCode();

    /** Extra detail saved in the CSV (for vegetables: the crop name). */
    public String extraDetail() {
        return "";
    }
}
