package com.himagar.model;

import java.time.LocalDate;

/**
 * A lot of potatoes (alu).
 *
 * INHERITANCE : "PotatoLot IS-A StoredCrop". Reuses all fields and checks via super(...).
 * POLYMORPHISM: overrides rentPerKg() with its own rate.
 * OVERLOADING : two constructors with different parameter lists.
 */
public class PotatoLot extends StoredCrop {

    public static final double RATE = 6.00;
    public static final String LABEL = "Potato (Alu)";

    /** Full constructor. */
    public PotatoLot(String lotId, String farmerName, String phone, double weightKg, LocalDate storedOn) {
        super(lotId, farmerName, phone, weightKg, storedOn);
    }

    /** CONSTRUCTOR OVERLOADING + CHAINING: no date given -> use today, via this(...). */
    public PotatoLot(String lotId, String farmerName, String phone, double weightKg) {
        this(lotId, farmerName, phone, weightKg, LocalDate.now());
    }

    @Override
    public double rentPerKg() {
        return RATE;
    }

    @Override
    public String cropLabel() {
        return LABEL;
    }

    @Override
    public String typeCode() {
        return "POTATO";
    }
}
