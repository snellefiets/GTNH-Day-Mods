package com.snellefiets.daydiningtable.food;

/** An occupied slot of the table, as the {@link Chooser} sees it. */
final class Dish {

    final int slot;
    /** Half drumsticks it gives right now. */
    final int points;
    /** Half drumsticks it gives to someone who has not grown tired of it. */
    final int fullPoints;
    final Familiarity familiarity;
    private boolean justEaten;

    Dish(int slot, int points, int fullPoints, Familiarity familiarity) {
        this.slot = slot;
        this.points = points;
        this.fullPoints = fullPoints;
        this.familiarity = familiarity;
    }

    Dish withoutEffect() {
        return new Dish(slot, 0, fullPoints, familiarity);
    }

    Dish afterEatingIt() {
        Dish dish = new Dish(slot, points, fullPoints, familiarity);
        dish.justEaten = true;
        return dish;
    }

    /** Was the last bite of this meal the same food? */
    boolean wasJustEaten() {
        return justEaten;
    }

    boolean hasFullEffect() {
        return points >= fullPoints;
    }
}
