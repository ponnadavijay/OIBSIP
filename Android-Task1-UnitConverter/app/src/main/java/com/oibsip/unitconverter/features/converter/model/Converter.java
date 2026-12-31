package com.oibsip.unitconverter.features.converter.model;

import java.math.BigDecimal;
import java.math.MathContext;

/** Pure conversion rules, with no Android code. Decimals avoid results like 0.30000000000000004. */
public final class Converter {
    private static final MathContext EXACT = MathContext.DECIMAL128;
    private static final MathContext DISPLAY = new MathContext(10);
    private static final BigDecimal KELVIN_OFFSET = new BigDecimal("273.15");
    private static final BigDecimal THIRTY_TWO = new BigDecimal("32");
    private static final BigDecimal FIVE = new BigDecimal("5");
    private static final BigDecimal NINE = new BigDecimal("9");

    private Converter() {}

    public static BigDecimal convert(BigDecimal value, MeasurementUnit from, MeasurementUnit to) {
        if (from.category != to.category) throw new IllegalArgumentException("Units measure different things");
        if (from.category == Category.TEMPERATURE) return fromKelvin(toKelvin(value, from), to);
        return value.multiply(from.factor, EXACT).divide(to.factor, EXACT);
    }

    /** Lengths, weights and volumes stop at zero; temperatures stop at absolute zero. */
    public static boolean isPossible(BigDecimal value, MeasurementUnit unit) {
        BigDecimal lowest = unit.category == Category.TEMPERATURE ? toKelvin(value, unit) : value;
        return lowest.signum() >= 0;
    }

    /** Ten significant digits, without trailing zeros. */
    public static String format(BigDecimal value) {
        BigDecimal rounded = value.round(DISPLAY).stripTrailingZeros();
        int exponent = rounded.precision() - rounded.scale();
        boolean readable = rounded.signum() == 0 || (exponent > -7 && exponent <= 15);
        return readable ? rounded.toPlainString() : rounded.toString();
    }

    private static BigDecimal toKelvin(BigDecimal value, MeasurementUnit from) {
        switch (from) {
            case CELSIUS:
                return value.add(KELVIN_OFFSET);
            case FAHRENHEIT:
                return value.subtract(THIRTY_TWO).multiply(FIVE).divide(NINE, EXACT).add(KELVIN_OFFSET);
            default:
                return value;
        }
    }

    private static BigDecimal fromKelvin(BigDecimal kelvin, MeasurementUnit to) {
        switch (to) {
            case CELSIUS:
                return kelvin.subtract(KELVIN_OFFSET);
            case FAHRENHEIT:
                return kelvin.subtract(KELVIN_OFFSET).multiply(NINE).divide(FIVE, EXACT).add(THIRTY_TWO);
            default:
                return kelvin;
        }
    }
}
