package com.oibsip.unitconverter.features.converter.model;

import java.math.BigDecimal;

/**
 * Factors convert to the base unit of each category: metre, kilogram, litre.
 * Temperatures have no factor because they also need an offset; see Converter.
 */
public enum MeasurementUnit {
    // Length
    MILLIMETRE(Category.LENGTH, "Millimetres", "mm", "0.001"),
    CENTIMETRE(Category.LENGTH, "Centimetres", "cm", "0.01"),
    METRE(Category.LENGTH, "Metres", "m", "1"),
    KILOMETRE(Category.LENGTH, "Kilometres", "km", "1000"),
    INCH(Category.LENGTH, "Inches", "in", "0.0254"),
    FOOT(Category.LENGTH, "Feet", "ft", "0.3048"),
    YARD(Category.LENGTH, "Yards", "yd", "0.9144"),
    MILE(Category.LENGTH, "Miles", "mi", "1609.344"),
    // Weight
    MILLIGRAM(Category.WEIGHT, "Milligrams", "mg", "0.000001"),
    GRAM(Category.WEIGHT, "Grams", "g", "0.001"),
    KILOGRAM(Category.WEIGHT, "Kilograms", "kg", "1"),
    TONNE(Category.WEIGHT, "Tonnes", "t", "1000"),
    OUNCE(Category.WEIGHT, "Ounces", "oz", "0.028349523125"),
    POUND(Category.WEIGHT, "Pounds", "lb", "0.45359237"),
    // Volume
    MILLILITRE(Category.VOLUME, "Millilitres", "ml", "0.001"),
    LITRE(Category.VOLUME, "Litres", "L", "1"),
    CUBIC_METRE(Category.VOLUME, "Cubic metres", "m³", "1000"),
    US_CUP(Category.VOLUME, "US cups", "cup", "0.2365882365"),
    US_GALLON(Category.VOLUME, "US gallons", "gal", "3.785411784"),
    // Temperature
    CELSIUS(Category.TEMPERATURE, "Celsius", "°C", null),
    FAHRENHEIT(Category.TEMPERATURE, "Fahrenheit", "°F", null),
    KELVIN(Category.TEMPERATURE, "Kelvin", "K", null);

    final Category category;
    final BigDecimal factor;
    private final String label;
    private final String symbol;

    MeasurementUnit(Category category, String label, String symbol, String factor) {
        this.category = category;
        this.label = label;
        this.symbol = symbol;
        this.factor = factor == null ? null : new BigDecimal(factor);
    }

    public String symbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return label + " (" + symbol + ")";
    }
}
