package com.oibsip.reservation.backend.shared;

/** The message is written for the user and shown as it is. */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
