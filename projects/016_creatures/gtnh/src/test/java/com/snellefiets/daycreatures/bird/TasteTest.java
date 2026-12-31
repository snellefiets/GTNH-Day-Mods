package com.snellefiets.daycreatures.bird;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.mind.Chooser;
import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.mind.Needs;
import com.snellefiets.daycreatures.mind.Temperament;
import com.snellefiets.daycreatures.seat.Seat;

class TasteTest {

    private static final int LANDINGS = 20000;
    private static final int SHORTEST_BREAK = 200;
    private static final int LONGEST_BREAK = 1200;
    private static final double[] HERE = { 0, 64, 0 };

    private final Random random = new Random(5);

    private static Seat built(double x, double height) {
        return new Seat(new double[] { x, 64 + height, 0 }, Seat.Kind.BUILT, (int) height);
    }

    /** Lives through many places the way a bird does. */
    private double shareOnBuildings(Temperament temperament) {
        Needs needs = new Needs();
        int built = 0;
        for (int i = 0; i < LANDINGS; i++) {
            needs.pass(SHORTEST_BREAK + random.nextInt(LONGEST_BREAK - SHORTEST_BREAK), temperament);
            Goal goal = Chooser.choose(needs, temperament, false, false, random);
            Seat.Kind wish = Taste.wish(goal, true, random);
            if (wish == Seat.Kind.BUILT) built++;
            if (wish == Seat.Kind.GROUND) needs.hunger = 0;
            else needs.curiosity = 0;
            if (goal == Goal.REST) needs.tiredness = 0;
        }
        return (double) built / LANDINGS;
    }

    @Test
    void aboutEverySecondLandingIsOnABuilding() {
        for (int i = 0; i < 20; i++) {
            double share = shareOnBuildings(Temperament.roll(random));
            assertTrue(share > 0.35 && share < 0.65, "share " + share);
        }
    }

    @Test
    void withoutBuildingsTreesDo() {
        assertEquals(Seat.Kind.NATURAL, Taste.wish(Goal.EXPLORE, false, random));
        assertEquals(Seat.Kind.GROUND, Taste.wish(Goal.FORAGE, true, random));
    }

    /** How high the first choice is on average, among a fence, a roof and a chimney. */
    private double favorite(BirdKind kind) {
        List<Seat> seats = new ArrayList<>();
        for (int x = 4; x < 12; x++) {
            seats.add(built(x, 1));
            seats.add(built(x, 4));
        }
        seats.add(built(12, 12));
        double sum = 0;
        for (int i = 0; i < 1000; i++) sum += Taste.sorted(kind, seats, HERE, random)
            .get(0).drop;
        return sum / 1000;
    }

    @Test
    void theCrowSitsHighestAndTheRobinLowest() {
        assertEquals(12, favorite(BirdKind.CROW), 0.2);
        assertTrue(favorite(BirdKind.ROBIN) < 2, "robin " + favorite(BirdKind.ROBIN));
        assertTrue(favorite(BirdKind.BLUE_TIT) > favorite(BirdKind.ROBIN) + 0.5);
    }

    @Test
    void ratherCloseThanFar() {
        List<Seat> seats = new ArrayList<>();
        seats.add(built(5, 1));
        seats.add(built(60, 1));
        for (int i = 0; i < 100; i++) assertEquals(
            5,
            Taste.sorted(BirdKind.ROBIN, seats, HERE, random)
                .get(0).x);
    }
}
