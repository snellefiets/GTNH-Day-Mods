package com.snellefiets.daydiningtable.food;

import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

/** What is next? In turn everything that still helps and fits completely into the hunger. */
public final class Chooser {

    /** The hunger bar has this many half drumsticks. */
    static final int FULL = 20;

    private static final Comparator<Dish> ORDER = Comparator.comparingInt((Dish d) -> d.familiarity.count)
        .thenComparing(d -> !d.familiarity.neverEaten)
        .thenComparingInt(d -> d.familiarity.lastPosition)
        .thenComparing(
            Comparator.comparingInt((Dish d) -> d.points)
                .reversed())
        .thenComparingInt(d -> d.slot);

    private Chooser() {}

    /** Does food that gives this many half drumsticks fill you up at all right now? */
    public static boolean helps(int points) {
        return points >= 1;
    }

    /** null = none of them, {@link #whyNot} tells the reason. */
    @Nullable
    static Dish choose(List<Dish> menu, int hunger) {
        int room = FULL - hunger;
        return menu.stream()
            // What gives more than a whole bar only fits on a completely empty stomach
            .filter(d -> helps(d.points) && Math.min(d.points, FULL) <= room)
            .min(ORDER)
            .orElse(null);
    }

    static MealState whyNot(List<Dish> menu) {
        if (menu.isEmpty()) return MealState.EMPTY;
        return menu.stream()
            .anyMatch(d -> helps(d.points)) ? MealState.TOO_BIG : MealState.NOTHING_HELPS;
    }
}
