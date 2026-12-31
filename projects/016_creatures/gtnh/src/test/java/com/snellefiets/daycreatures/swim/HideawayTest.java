package com.snellefiets.daycreatures.swim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

class HideawayTest {

    private static final double FAR_ENOUGH = 10;
    private static final double[] HERE = { 0, 0 };
    private static final double[] DANGER = { 6, 0 };

    private static double fromDanger(double[] there) {
        return Math.hypot(there[0] - DANGER[0], there[1] - DANGER[1]);
    }

    @Test
    void straightAwayInAWideLake() {
        double[] there = Hideaway.choose(HERE, DANGER, (angle, furthest) -> furthest);
        assertEquals(-18, there[0], 1e-9);
        assertEquals(0, there[1], 1e-9);
    }

    /** It runs from north to south, and the danger stands on one bank. */
    @Test
    void alongANarrowRiver() {
        Hideaway.Lake river = (angle, furthest) -> Math.min(furthest, 2 / Math.max(1e-9, Math.abs(Math.cos(angle))));
        double[] there = Hideaway.choose(HERE, DANGER, river);
        assertTrue(Math.abs(there[1]) >= FAR_ENOUGH, there[0] + " " + there[1]);
        assertTrue(fromDanger(there) >= FAR_ENOUGH);
    }

    @Test
    void inAPondAsFarAwayAsItGets() {
        double[] there = Hideaway.choose(HERE, DANGER, (angle, furthest) -> 3);
        assertEquals(-3, there[0], 1e-9);
    }

    /** Behind it there is only a little water, but a long arm leads past the danger. */
    @Test
    void ratherFarThanStraightAway() {
        Hideaway.Lake bay = (angle, furthest) -> Math.sin(angle) > 0.9 ? 12 : 4;
        double[] there = Hideaway.choose(HERE, DANGER, bay);
        assertTrue(there[1] > 11, there[0] + " " + there[1]);
    }

    @Test
    void staysWhereItIsWithoutRoom() {
        assertEquals(HERE, Hideaway.choose(HERE, DANGER, (angle, furthest) -> 0));
    }

    /** A long arm leads towards the danger and past it, but behind it there is a little water too. */
    @Test
    void neverPastTheDanger() {
        Hideaway.Lake arm = (angle, furthest) -> Math.cos(angle) > 0.99 ? 11 : 2;
        double[] there = Hideaway.choose(HERE, DANGER, arm);
        assertEquals(8, fromDanger(there), 1e-9);
    }

    @Test
    void neverCloserThanItWas() {
        Random random = new Random(5);
        for (int i = 0; i < 500; i++) {
            long lake = random.nextLong();
            Hideaway.Lake drawn = (angle, furthest) -> new Random(lake + Math.round(angle * 100)).nextDouble()
                * furthest;
            assertTrue(fromDanger(Hideaway.choose(HERE, DANGER, drawn)) >= fromDanger(HERE));
        }
    }
}
