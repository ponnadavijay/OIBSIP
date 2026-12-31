package com.oibsip.calculator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.oibsip.calculator.features.calculator.model.CalculatorEngine;
import java.util.Random;
import org.junit.Test;

public class CalculatorEngineTest {
    private final CalculatorEngine engine = new CalculatorEngine();

    /** Keys: digits . + - * / = and C (clear), B (backspace). */
    private String press(String keys) {
        for (char key : keys.toCharArray()) {
            switch (key) {
                case '.': engine.point(); break;
                case '+': engine.operator(CalculatorEngine.ADD); break;
                case '-': engine.operator(CalculatorEngine.SUBTRACT); break;
                case '*': engine.operator(CalculatorEngine.MULTIPLY); break;
                case '/': engine.operator(CalculatorEngine.DIVIDE); break;
                case '=': engine.evaluate(); break;
                case 'C': engine.clear(); break;
                case 'B': engine.backspace(); break;
                default: engine.digit(key);
            }
        }
        return engine.hasError() ? "Error" : engine.display();
    }

    private void check(String expected, String keys) {
        engine.clear();
        assertEquals(keys, expected, press(keys));
    }

    @Test
    public void arithmetic() {
        check("11", "5+3*2=");
        check("0.3", ".1+.2=");
        check("4", "10-2*3=");
        check("−7", "3-10=");
        check("0.3333333333", "1/3=");
        check("1", "1/3*3=");
        check("−6", "-2*3=");
    }

    @Test
    public void chainingAndEditing() {
        check("20", "5+5=*2=");
        check("3", "5+5=3");
        check("8", "5*+3=");
        check("5", "5+=");
        check("12", "123B");
        check("0", "1BB");
        check("0", "12C");
        check("7", "007");
        check("1.25", "1.2.5");
        check("5", "5==");
    }

    @Test
    public void errorsRecover() {
        check("Error", "5/0=");
        check("Error", "0/0=");
        check("7", "5/0=7");
        check("0+", "5/0=+");
        check("0", "5/0=B");
        check("Error", "999999999999999*999999999999999=");
    }

    @Test
    public void survivesRandomTapping() {
        Random random = new Random(7);
        String keys = "0123456789.+-*/=CB";
        for (int i = 0; i < 200_000; i++) {
            press(String.valueOf(keys.charAt(random.nextInt(keys.length()))));
            assertTrue(engine.display().length() <= 60);
        }
    }
}
