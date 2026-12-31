package com.snellefiets.daycreatures.mind;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

class DriftTest {

    private static final double[] SOUTH = { 0, 1 };
    private static final List<double[]> NOBODY = Collections.emptyList();

    private static List<double[]> at(double... xz) {
        double[][] points = new double[xz.length / 2][];
        for (int i = 0; i < points.length; i++) points[i] = new double[] { xz[2 * i], xz[2 * i + 1] };
        return Arrays.asList(points);
    }

    private static void points(double x, double z, double[] way) {
        assertEquals(x, way[0], 0.01);
        assertEquals(z, way[1], 0.01);
    }

    @Test
    void awayFromTheOthers() {
        points(1, 0, Drift.direction(0, 0, SOUTH, at(-5, 0, -9, 0), NOBODY, null, 0));
        points(0, 1, Drift.direction(0, 0, SOUTH, at(-40, 0), NOBODY, null, 0));
    }

    @Test
    void theClosestCountsMost() {
        double[] way = Drift.direction(0, 0, SOUTH, at(-4, 0, 0, 20), NOBODY, null, 0);
        assertTrue(way[0] > 0.9, "mostly away from the one 4 blocks away");
        assertTrue(way[1] < 0);
    }

    @Test
    void fromTheSamePlaceEveryOneGoesItsOwnWay() {
        points(0, 1, Drift.direction(0, 0, SOUTH, at(0, 0, 0, 0), at(3, 0), null, 0), 0.15);
    }

    private static void points(double x, double z, double[] way, double tolerance) {
        assertEquals(x, way[0], tolerance);
        assertEquals(z, way[1], tolerance);
    }

    @Test
    void awayFromHomes() {
        points(-1, 0, Drift.direction(0, 0, SOUTH, NOBODY, at(30, 0), null, 0));
        points(0, 1, Drift.direction(0, 0, SOUTH, NOBODY, at(80, 0), null, 0));
    }

    @Test
    void notCloserToAHome() {
        assertTrue(Drift.closerToHome(0, 0, 10, 0, at(20, 0)));
        assertFalse(Drift.closerToHome(0, 0, -10, 0, at(20, 0)));
        assertTrue(Drift.closerToHome(0, 0, -10, 0, at(20, 0, -30, 0)));
        assertFalse(Drift.closerToHome(0, 0, 10, 0, at(100, 0)), "that one is far away anyway");
    }

    @Test
    void keepsGoingAndTurnsOff() {
        double[] east = { 1, 0 };
        points(1, 0, Drift.direction(0, 0, SOUTH, NOBODY, NOBODY, east, 0));
        points(0, 1, Drift.direction(0, 0, SOUTH, NOBODY, NOBODY, east, 90));
        double[] way = Drift.direction(0, 0, SOUTH, at(-1, 3), at(9, 9), east, 25);
        assertEquals(1, Math.hypot(way[0], way[1]), 1e-9);
    }
}
