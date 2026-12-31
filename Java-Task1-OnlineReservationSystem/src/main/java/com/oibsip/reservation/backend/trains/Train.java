package com.oibsip.reservation.backend.trains;

import java.util.List;

/** Stations are listed in travel order. */
public record Train(int number, String name, List<String> route) {
    public boolean goesFrom(String from, String to) {
        int start = route.indexOf(from);
        return start >= 0 && start < route.indexOf(to);
    }
}
