package com.oibsip.library.app.features.reservations;

/** position: 1 is first in line. ready: a copy is on the shelf for this member. */
public record Reservation(long bookId, String title, int position, boolean ready) {}
