package com.oibsip.reservation.backend.auth;

/** The person who is logged in. */
public record Account(String username, String fullName, boolean isAdmin) {
    public String displayName() {
        return fullName.isEmpty() ? username : fullName;
    }
}
