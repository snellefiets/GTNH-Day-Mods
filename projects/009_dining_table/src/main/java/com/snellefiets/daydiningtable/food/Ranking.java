package com.snellefiets.daydiningtable.food;

import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;

/** Which food comes first, going by how much it fills right now? The names are part of every saved world. */
public enum Ranking {

    STRONGEST,
    WEAKEST,
    RANDOM;

    Comparator<Dish> order(Random random) {
        return switch (this) {
            case STRONGEST -> Comparator.comparingInt((Dish d) -> d.points)
                .reversed();
            case WEAKEST -> Comparator.comparingInt((Dish d) -> d.points);
            case RANDOM -> drawLots(random);
        };
    }

    /** Every dish keeps its number, otherwise comparing would contradict itself. */
    private static Comparator<Dish> drawLots(Random random) {
        Map<Dish, Integer> lots = new IdentityHashMap<>();
        return Comparator.comparingInt((Dish d) -> lots.computeIfAbsent(d, any -> random.nextInt()));
    }
}
