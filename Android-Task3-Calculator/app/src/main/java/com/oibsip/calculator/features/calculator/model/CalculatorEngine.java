package com.oibsip.calculator.features.calculator.model;

/** Turns key presses into an expression and a result. Contains no Android code. */
public final class CalculatorEngine {
    public static final char ADD = '+';
    public static final char SUBTRACT = '−';
    public static final char MULTIPLY = '×';
    public static final char DIVIDE = '÷';

    private static final int MAX_LENGTH = 60;
    private static final int MAX_DIGITS = 15;

    private final StringBuilder input = new StringBuilder();
    private String history = "";
    private boolean showsResult;
    private boolean error;

    public void digit(char digit) {
        if (showsResult || error) clear();
        int start = numberStart();
        String number = input.substring(start);
        if (number.equals("0")) input.setLength(start);
        else if (number.replace(".", "").length() >= MAX_DIGITS) return;
        append(digit);
    }

    public void point() {
        if (showsResult || error) clear();
        String number = input.substring(numberStart());
        if (number.contains(".")) return;
        if (number.isEmpty()) append('0');
        append('.');
    }

    /** Continues from a result, and replaces an operator that was just typed. */
    public void operator(char operator) {
        if (error) clear();
        startEditing();
        dropTrailingPoint();
        if (input.length() > 0 && isOperator(last())) {
            // A lone leading minus is a sign, so there is nothing before it to operate on.
            if (input.length() == 1) return;
            input.setLength(input.length() - 1);
        }
        if (input.length() == 0 && operator != SUBTRACT) append('0');
        append(operator);
    }

    public void backspace() {
        if (error) {
            clear();
            return;
        }
        startEditing();
        if (input.length() > 0) input.setLength(input.length() - 1);
    }

    public void clear() {
        input.setLength(0);
        history = "";
        showsResult = false;
        error = false;
    }

    public void evaluate() {
        if (showsResult || error) return;
        dropTrailingPoint();
        if (input.length() > 0 && isOperator(last())) input.setLength(input.length() - 1);
        if (input.length() == 0) return;

        history = input + " =";
        try {
            String result = Evaluator.evaluate(input.toString());
            input.setLength(0);
            input.append(result);
            showsResult = true;
        } catch (ArithmeticException e) {
            input.setLength(0);
            error = true;
        }
    }

    public String display() {
        return input.length() == 0 ? "0" : input.toString();
    }

    public String history() {
        return history;
    }

    public boolean hasError() {
        return error;
    }

    /** For keeping the calculation when the screen rotates. */
    public String[] save() {
        return new String[] {input.toString(), history, String.valueOf(showsResult), String.valueOf(error)};
    }

    public void restore(String[] saved) {
        input.setLength(0);
        input.append(saved[0]);
        history = saved[1];
        showsResult = Boolean.parseBoolean(saved[2]);
        error = Boolean.parseBoolean(saved[3]);
    }

    static boolean isOperator(char c) {
        return c == ADD || c == SUBTRACT || c == MULTIPLY || c == DIVIDE;
    }

    private void startEditing() {
        showsResult = false;
        history = "";
    }

    private void append(char c) {
        if (input.length() < MAX_LENGTH) input.append(c);
    }

    private void dropTrailingPoint() {
        if (input.length() > 0 && last() == '.') input.setLength(input.length() - 1);
    }

    private char last() {
        return input.charAt(input.length() - 1);
    }

    /** Index where the number being typed begins. */
    private int numberStart() {
        int i = input.length();
        while (i > 0 && !isOperator(input.charAt(i - 1))) i--;
        return i;
    }
}
