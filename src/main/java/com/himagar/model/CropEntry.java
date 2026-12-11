package com.himagar.model;

import java.time.LocalDate;

/**
 * One crop the farmer is about to store, before it gets a lot ID.
 *
 * RECORD (Java 16+): a short, immutable data class. Java writes the
 * constructor, getters (potato(), cropName(), weightKg()), equals(),
 * hashCode() and toString() for us.
 */
public record CropEntry(boolean potato, String cropName, double weightKg) {

    /** COMPACT CONSTRUCTOR: validation for a record. */
    public CropEntry {
        if (Double.isNaN(weightKg) || weightKg <= 0) {
            throw new IllegalArgumentException("Weight must be more than 0 kg.");
        }
        if (!potato && (cropName == null || cropName.isBlank())) {
            throw new IllegalArgumentException("Crop name cannot be empty.");
        }
        cropName = potato ? PotatoLot.LABEL : cropName.trim();
    }

    public double rentPerKg() {
        return potato ? PotatoLot.RATE : VegetableLot.RATE;
    }

    public double rent() {
        return weightKg * rentPerKg();
    }

    /**
     * FACTORY METHOD: builds the right subclass. The caller only sees StoredCrop
     * (polymorphism), and does not need to know which class was created.
     */
    public StoredCrop toLot(String lotId, String farmerName, String phone, LocalDate storedOn) {
        return potato
                ? new PotatoLot(lotId, farmerName, phone, weightKg, storedOn)
                : new VegetableLot(lotId, farmerName, phone, weightKg, storedOn, cropName);
    }
}
