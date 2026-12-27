package com.snellefiets.daydiningtable.food;

/** An occupied slot of the table, as the {@link Chooser} sees it. */
final class Dish {

    final int slot;
    /** Half drumsticks it gives right now. */
    final int points;
    final Familiarity familiarity;

    Dish(int slot, int points, Familiarity familiarity) {
        this.slot = slot;
        this.points = points;
        this.familiarity = familiarity;
    }
}
