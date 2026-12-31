package com.oibsip.reservation.backend.booking;

/** What the user typed, before any checks. */
public record BookingRequest(String passenger, String trainNumber, TravelClass travelClass, String journeyDate,
        String source, String destination) {}
