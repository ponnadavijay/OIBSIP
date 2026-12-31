package com.oibsip.reservation.backend.booking;

import java.time.LocalDate;

public record Booking(String pnr, String username, String passenger, int trainNumber, String trainName,
        TravelClass travelClass, LocalDate journeyDate, String source, String destination) {}
