package com.snellefiets.daycreatures.bird;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.seat.Seat;

/** Where each kind of bird likes to sit. */
final class Taste {

    /** Every now and then all of them come down to the ground, so about every second landing is on a building. */
    private static final float BUILT = 0.75F;

    /** Points for each block a crow sits higher. */
    private static final double HIGH = 1;
    /** Points a small bird loses for each block more or less than its favorite height above the ground. */
    private static final double WRONG_HEIGHT = 1;
    private static final double ROBIN_HEIGHT = 1;
    private static final double BLUE_TIT_HEIGHT = 3;
    /** From there it hears every mouse, and it is quickly down. */
    private static final double OWL_HEIGHT = 6;
    /** Points lost for each block of the way. */
    private static final double FAR = 0.1;
    private static final double CHANCE = 4;

    private Taste() {}

    /** @param hasBuildings is there a seat on something built? */
    static Seat.Kind wish(Goal goal, boolean hasBuildings, Random random) {
        if (goal == Goal.FORAGE) return Seat.Kind.GROUND;
        return hasBuildings && random.nextFloat() < BUILT ? Seat.Kind.BUILT : Seat.Kind.NATURAL;
    }

    /** The best ones first. */
    static List<Seat> sorted(BirdKind kind, List<Seat> seats, double[] from, Random random) {
        Map<Seat, Double> points = new IdentityHashMap<>();
        for (Seat seat : seats) points.put(seat, points(kind, seat, from) + random.nextDouble() * CHANCE);
        List<Seat> sorted = new ArrayList<>(seats);
        Collections.sort(sorted, Comparator.comparingDouble(seat -> -points.get(seat)));
        return sorted;
    }

    private static double points(BirdKind kind, Seat seat, double[] from) {
        double way = seat.distance(from[0], from[2]) * FAR;
        if (kind == BirdKind.CROW) return seat.y * HIGH - way;
        return -Math.abs(seat.drop - favorite(kind)) * WRONG_HEIGHT - way;
    }

    private static double favorite(BirdKind kind) {
        if (kind == BirdKind.OWL) return OWL_HEIGHT;
        return kind == BirdKind.ROBIN ? ROBIN_HEIGHT : BLUE_TIT_HEIGHT;
    }
}
