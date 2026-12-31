package com.snellefiets.daycreatures.mind;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ThreatTest {

    private static final double STAND = 0;
    private static final double SNEAK = 0.065;
    private static final double WALK = 0.216;
    private static final double SPRINT = 0.28;

    @Test
    void runningScaresWithinEight() {
        assertTrue(Threat.scares(7.9, SPRINT, true, false));
        assertFalse(Threat.scares(8.1, SPRINT, true, false));
        assertTrue(Threat.scares(7.9, SPRINT, false, false), "riding or flying counts like running");
    }

    @Test
    void walkingScaresWithinThree() {
        assertTrue(Threat.scares(2.9, WALK, false, false));
        assertFalse(Threat.scares(3.1, WALK, false, false));
    }

    @Test
    void standingAndSneakingScareWithinTwo() {
        assertTrue(Threat.scares(1.9, STAND, false, false));
        assertFalse(Threat.scares(2.1, STAND, false, false));
        assertTrue(Threat.scares(1.9, SNEAK, false, true));
        assertFalse(Threat.scares(2.1, SNEAK, false, true));
    }
}
