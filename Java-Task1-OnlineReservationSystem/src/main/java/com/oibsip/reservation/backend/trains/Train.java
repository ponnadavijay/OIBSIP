package com.oibsip.reservation.backend.trains;

import java.util.List;

/** Stations are listed in travel order. */
public record Train(int number, String name, List<String> route) {}
