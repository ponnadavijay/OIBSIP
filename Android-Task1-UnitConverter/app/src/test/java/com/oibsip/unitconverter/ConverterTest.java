package com.oibsip.unitconverter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.oibsip.unitconverter.features.converter.model.Converter;
import com.oibsip.unitconverter.features.converter.model.MeasurementUnit;
import java.math.BigDecimal;
import org.junit.Test;

public class ConverterTest {
    private static String convert(String value, MeasurementUnit from, MeasurementUnit to) {
        return Converter.format(Converter.convert(new BigDecimal(value), from, to));
    }

    @Test
    public void convertsKnownValues() {
        assertEquals("1", convert("2.54", MeasurementUnit.CENTIMETRE, MeasurementUnit.INCH));
        assertEquals("1.609344", convert("1", MeasurementUnit.MILE, MeasurementUnit.KILOMETRE));
        assertEquals("453.59237", convert("1", MeasurementUnit.POUND, MeasurementUnit.GRAM));
        assertEquals("3785.411784", convert("1", MeasurementUnit.US_GALLON, MeasurementUnit.MILLILITRE));
        assertEquals("0", convert("0", MeasurementUnit.MILE, MeasurementUnit.INCH));
    }

    @Test
    public void convertsTemperatures() {
        assertEquals("212", convert("100", MeasurementUnit.CELSIUS, MeasurementUnit.FAHRENHEIT));
        assertEquals("-40", convert("-40", MeasurementUnit.FAHRENHEIT, MeasurementUnit.CELSIUS));
        assertEquals("273.15", convert("0", MeasurementUnit.CELSIUS, MeasurementUnit.KELVIN));
    }

    @Test
    public void knowsImpossibleValues() {
        assertFalse(Converter.isPossible(new BigDecimal("-1"), MeasurementUnit.METRE));
        assertFalse(Converter.isPossible(new BigDecimal("-273.16"), MeasurementUnit.CELSIUS));
        assertTrue(Converter.isPossible(new BigDecimal("-273.15"), MeasurementUnit.CELSIUS));
        assertTrue(Converter.isPossible(new BigDecimal("-459.67"), MeasurementUnit.FAHRENHEIT));
    }
}
