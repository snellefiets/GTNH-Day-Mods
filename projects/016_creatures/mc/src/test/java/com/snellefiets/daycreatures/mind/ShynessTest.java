package com.snellefiets.daycreatures.mind;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ShynessTest {

    private static final double WALKING = 0.216;
    private static final double RIDING = 0.5;

    private final Shyness crow = new Shyness(8);
    private final Shyness robin = new Shyness(3);

    @Test
    void keepsItsDistance() {
        assertTrue(crow.scares(7.9, WALKING, false, false));
        assertFalse(crow.scares(8.1, WALKING, false, false));
        assertTrue(robin.scares(2.9, 0, false, false));
        assertFalse(robin.scares(3.1, WALKING, false, false));
    }

    @Test
    void whoRunsScaresFromTwiceAsFar() {
        assertTrue(crow.scares(15.9, WALKING, true, false));
        assertTrue(crow.scares(15.9, RIDING, false, false));
        assertFalse(crow.scares(16.1, RIDING, true, false));
    }

    @Test
    void whoSneaksGetsCloseEnoughForANameTag() {
        assertFalse(crow.scares(2.6, 0.065, false, true));
        assertTrue(crow.scares(2.4, 0.065, false, true));
        assertFalse(robin.scares(1.6, 0.065, false, true));
    }
}
