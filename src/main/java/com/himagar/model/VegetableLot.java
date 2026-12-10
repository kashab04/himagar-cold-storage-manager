package com.himagar.model;

import java.time.LocalDate;

/**
 * A lot of a sensitive crop: onion, carrot, tomato, etc.
 *
 * INHERITANCE : extends StoredCrop and adds one more private field, cropName.
 * POLYMORPHISM: rentPerKg() = 7.50 BDT, and the label is the crop's own name.
 */
public class VegetableLot extends StoredCrop {

    public static final double RATE = 7.50;

    private final String cropName;

    public VegetableLot(String lotId, String farmerName, String phone, double weightKg,
                        LocalDate storedOn, String cropName) {
        super(lotId, farmerName, phone, weightKg, storedOn);
        this.cropName = requireText(cropName, "Crop name");
    }

    public String getCropName() {
        return cropName;
    }

    @Override
    public double rentPerKg() {
        return RATE;
    }

    @Override
    public String cropLabel() {
        return cropName;
    }

    @Override
    public String typeCode() {
        return "VEGETABLE";
    }

    @Override
    public String extraDetail() {
        return cropName;
    }
}
