package com.snellefiets.daydiningtable.food;

import java.util.Comparator;

/** How well a player knows a food. The table serves the unfamiliar first. */
final class Familiarity {

    static final int NOT_RECENTLY = -1;
    /** For every food when nobody keeps a history. */
    static final Familiarity UNKNOWN = new Familiarity();

    static final Comparator<Familiarity> RAREST_FIRST = Comparator.comparingInt((Familiarity f) -> f.count)
        .thenComparing(f -> !f.neverEaten);

    /** How many of the last meals were this food. */
    final int count;
    /** Position in the list of the last meals, 0 is the oldest. */
    final int lastPosition;
    final boolean neverEaten;

    private Familiarity() {
        count = 0;
        lastPosition = NOT_RECENTLY;
        neverEaten = false;
    }

    Familiarity(int count, int lastPosition, boolean neverEaten) {
        this.count = count;
        this.lastPosition = lastPosition;
        this.neverEaten = neverEaten;
    }
}
