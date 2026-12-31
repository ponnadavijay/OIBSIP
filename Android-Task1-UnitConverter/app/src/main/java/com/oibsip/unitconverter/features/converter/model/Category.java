package com.oibsip.unitconverter.features.converter.model;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum Category {
    LENGTH("Length"),
    WEIGHT("Weight"),
    VOLUME("Volume"),
    TEMPERATURE("Temperature");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public List<MeasurementUnit> units() {
        return Arrays.stream(MeasurementUnit.values())
                .filter(unit -> unit.category == this)
                .collect(Collectors.toList());
    }

    @Override
    public String toString() {
        return label;
    }
}
