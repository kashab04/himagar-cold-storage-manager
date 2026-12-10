package com.himagar.model;

import java.time.LocalDate;

/**
 * A lot of potatoes (alu).
 *
 * INHERITANCE : reuses every field and check from StoredCrop through super(...).
 * POLYMORPHISM: gives its own rentPerKg() = 6.00 BDT and its own label.
 */
public class PotatoLot extends StoredCrop {

    public static final double RATE = 6.00;

    public PotatoLot(String lotId, String farmerName, String phone, double weightKg, LocalDate storedOn) {
        super(lotId, farmerName, phone, weightKg, storedOn);
    }

    @Override
    public double rentPerKg() {
        return RATE;
    }

    @Override
    public String cropLabel() {
        return "Potato (Alu)";
    }

    @Override
    public String typeCode() {
        return "POTATO";
    }
}
