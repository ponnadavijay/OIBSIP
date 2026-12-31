package com.oibsip.reservation.backend.booking;

public enum TravelClass {
    SLEEPER("Sleeper (SL)"),
    AC_3("AC 3 Tier (3A)"),
    AC_2("AC 2 Tier (2A)"),
    AC_1("AC First Class (1A)"),
    CHAIR("Chair Car (CC)");

    private final String label;

    TravelClass(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
