package com.snellefiets.daycreatures.swim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GlideTest {

    private static final double TOP = 0.15;
    private static final double THERE = 0.8;

    private final Glide glide = new Glide();
    private double x;
    private double z;
    /** The step before. */
    private double[] before = { 0, 0 };

    /** @return how many ticks it took */
    private int swimTo(double toX, double toZ) {
        for (int ticks = 0; ticks < 2000; ticks++) {
            if (Math.hypot(toX - x, toZ - z) <= THERE) return ticks;
            double[] step = glide.towards(toX - x, toZ - z, TOP);
            assertTrue(Math.hypot(step[0], step[1]) <= TOP + 1e-9, "never faster than told");
            assertTrue(Math.hypot(step[0] - before[0], step[1] - before[1]) < TOP / 3, "never with a jerk");
            before = step;
            x += step[0];
            z += step[1];
        }
        throw new AssertionError("it circles around " + toX + " " + toZ);
    }

    @Test
    void getsToEveryPointAroundIt() {
        for (int degrees = 0; degrees < 360; degrees += 15) {
            x = z = 0;
            double angle = Math.toRadians(degrees);
            int ticks = swimTo(Math.cos(angle) * 6, Math.sin(angle) * 6);
            assertTrue(ticks < 120, degrees + " degrees took " + ticks);
        }
    }

    @Test
    void comesToRest() {
        swimTo(6, 0);
        for (int i = 0; i < 40; i++) glide.slowDown();
        double[] step = glide.slowDown();
        assertEquals(0, Math.hypot(step[0], step[1]), 1e-6);
    }
}
