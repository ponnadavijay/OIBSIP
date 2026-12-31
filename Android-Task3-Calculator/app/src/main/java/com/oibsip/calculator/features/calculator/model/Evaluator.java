package com.oibsip.calculator.features.calculator.model;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayDeque;
import java.util.Deque;

/** Works out a finished expression such as "5+3×2". × and ÷ go before + and −. */
final class Evaluator {
    private static final BigDecimal LIMIT = new BigDecimal("1E15");
    private static final int DECIMALS = 10;

    private Evaluator() {}

    /** Throws ArithmeticException for division by zero and for results too large to show. */
    static String evaluate(String expression) {
        // Holds the terms to add up. × and ÷ change the newest term straight away.
        Deque<BigDecimal> terms = new ArrayDeque<>();
        char operator = '+';
        int start = 0;
        for (int i = 1; i <= expression.length(); i++) {
            boolean atEnd = i == expression.length();
            if (!atEnd && !CalculatorEngine.isOperator(expression.charAt(i))) continue;
            BigDecimal number = parse(expression.substring(start, i));
            switch (operator) {
                case CalculatorEngine.SUBTRACT:
                    terms.push(number.negate());
                    break;
                case CalculatorEngine.MULTIPLY:
                    terms.push(terms.pop().multiply(number, MathContext.DECIMAL128));
                    break;
                case CalculatorEngine.DIVIDE:
                    if (number.signum() == 0) throw new ArithmeticException("Division by zero");
                    terms.push(terms.pop().divide(number, MathContext.DECIMAL128));
                    break;
                default:
                    terms.push(number);
            }
            if (!atEnd) {
                operator = expression.charAt(i);
                start = i + 1;
            }
        }

        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal term : terms) total = total.add(term, MathContext.DECIMAL128);
        if (total.abs().compareTo(LIMIT) >= 0) throw new ArithmeticException("Result is too large");
        BigDecimal rounded = total.setScale(DECIMALS, RoundingMode.HALF_UP).stripTrailingZeros();
        return rounded.toPlainString().replace('-', CalculatorEngine.SUBTRACT);
    }

    /** Only the first number of an expression can carry a minus sign. */
    private static BigDecimal parse(String number) {
        return new BigDecimal(number.replace(CalculatorEngine.SUBTRACT, '-'));
    }
}
