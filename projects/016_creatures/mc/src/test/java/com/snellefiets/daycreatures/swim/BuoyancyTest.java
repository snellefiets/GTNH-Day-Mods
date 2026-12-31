package com.snellefiets.daycreatures.swim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BuoyancyTest {

    private static final double SURFACE = 62.889;

    private static double after(int ticks, double feet, double below) {
        for (int i = 0; i < ticks; i++) {
            double step = Buoyancy.step(feet, SURFACE, below);
            assertTrue(Math.abs(step) <= Buoyancy.FASTEST);
            feet += step;
        }
        return feet;
    }

    @Test
    void risesToTheSurfaceAndStaysThere() {
        assertEquals(SURFACE - Buoyancy.DRAUGHT, after(60, 58, 0), 1e-3);
        assertEquals(SURFACE - Buoyancy.DRAUGHT, after(60, 63.1, 0), 1e-3);
    }

    @Test
    void sinksAsDeepAsItWants() {
        assertEquals(SURFACE - Buoyancy.DRAUGHT - 3, after(60, SURFACE, 3), 1e-3);
    }
}
