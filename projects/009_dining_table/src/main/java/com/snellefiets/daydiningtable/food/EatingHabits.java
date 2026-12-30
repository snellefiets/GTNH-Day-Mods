package com.snellefiets.daydiningtable.food;

import java.util.Comparator;
import java.util.Random;

/** What the player has chosen for a table. */
public final class EatingHabits {

    public static final EatingHabits DEFAULT = new EatingHabits(Rotation.ONE_OF_EACH, Ranking.STRONGEST);

    private static final Comparator<Dish> UNFAMILIAR_FIRST = Comparator
        .comparing((Dish d) -> d.familiarity, Familiarity.RAREST_FIRST)
        .thenComparingInt(d -> d.familiarity.lastPosition)
        .thenComparingInt(d -> d.slot);

    public final Rotation rotation;
    public final Ranking ranking;

    public EatingHabits(Rotation rotation, Ranking ranking) {
        this.rotation = rotation;
        this.ranking = ranking;
    }

    public EatingHabits with(Rotation newRotation) {
        return new EatingHabits(newRotation, ranking);
    }

    public EatingHabits with(Ranking newRanking) {
        return new EatingHabits(rotation, newRanking);
    }

    Comparator<Dish> order(Random random) {
        return rotation.order.thenComparing(ranking.order(random))
            .thenComparing(UNFAMILIAR_FIRST);
    }

    /** Both choices in one number, for sending. */
    public int toNumber() {
        return rotation.ordinal() * Ranking.values().length + ranking.ordinal();
    }

    public static EatingHabits fromNumber(int number) {
        int rankings = Ranking.values().length;
        if (number < 0 || number >= Rotation.values().length * rankings) return DEFAULT;
        return new EatingHabits(Rotation.values()[number / rankings], Ranking.values()[number % rankings]);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof EatingHabits habits && habits.toNumber() == toNumber();
    }

    @Override
    public int hashCode() {
        return toNumber();
    }

    @Override
    public String toString() {
        return rotation + ", " + ranking;
    }
}
