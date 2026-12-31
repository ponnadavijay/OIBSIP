package com.oibsip.todo.frontend.shared;

import android.util.Patterns;
import android.widget.EditText;

/** Reads form fields and shows problems next to them. */
public final class Forms {
    private Forms() {}

    public static String text(EditText field) {
        return field.getText().toString().trim();
    }

    /** Shows the message on the field when the check fails. Returns the check. */
    public static boolean require(boolean valid, EditText field, int message) {
        field.setError(valid ? null : field.getContext().getString(message));
        if (!valid) field.requestFocus();
        return valid;
    }

    public static boolean isEmail(String text) {
        return Patterns.EMAIL_ADDRESS.matcher(text).matches();
    }

    public static boolean isStrongPassword(String text) {
        return text.length() >= 8 && text.matches(".*\\d.*");
    }
}
