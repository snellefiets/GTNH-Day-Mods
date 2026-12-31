package com.snellefiets.daycreatures.ground;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.function.DoubleUnaryOperator;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.ground.Edge.Support;

/** An animal without any width that walks to the east. */
class EdgeTest {

    private static final double Y = 64;
    private static final double STEP = 0.4;

    private double x;

    /** @param heights of the ground, depending on x */
    private Edge over(DoubleUnaryOperator heights) {
        return new Edge((dx, dz, lowest) -> {
            double height = heights.applyAsDouble(x + dx);
            return height > lowest ? height : Edge.NONE;
        }, 1);
    }

    private static DoubleUnaryOperator holeFromTwoOn(double deep) {
        return at -> at < 2 ? Y : Y - deep;
    }

    private void go(Edge edge, double feet, Support support) {
        x += edge.hold(STEP, 0, feet, support)[0];
    }

    @Test
    void itStopsAtTheEdgeOfAHole() {
        for (int deep = 2; deep <= 3; deep++) {
            x = 0;
            Edge edge = over(holeFromTwoOn(deep));
            for (int i = 0; i < 20; i++) go(edge, Y, Support.GROUND);
            assertTrue(x < 2 && x > 1.9, "stopped at " + x);
        }
    }

    @Test
    void oneBlockDownIsFine() {
        Edge edge = over(holeFromTwoOn(1));
        for (int i = 0; i < 20; i++) go(edge, Y, Support.GROUND);
        assertEquals(20 * STEP, x, 1e-9);
    }

    @Test
    void alongTheEdgeItKeepsGoing() {
        x = 1.9;
        assertArrayEquals(new double[] { 0, STEP }, over(holeFromTwoOn(3)).hold(0.3, STEP, Y, Support.GROUND), 0.06);
    }

    @Test
    void aLeapEndsAtTheEdgeToo() {
        Edge edge = over(holeFromTwoOn(3));
        go(edge, Y, Support.GROUND);
        for (int i = 0; i < 20; i++) go(edge, Y + 1, Support.NOTHING);
        assertTrue(x < 2, "landed at " + x);
    }

    @Test
    void aLeapDownASlopeIsNotHeldBack() {
        Edge edge = over(at -> Y - Math.floor(at));
        go(edge, Y, Support.GROUND);
        for (int i = 0; i < 10; i++) go(edge, Y + 1, Support.NOTHING);
        assertEquals(11 * STEP, x, 1e-9);
    }

    @Test
    void whoIsThrownFallsWhereverItGets() {
        Edge edge = over(holeFromTwoOn(3));
        go(edge, Y, Support.GROUND);
        edge.letGo();
        for (int i = 0; i < 10; i++) go(edge, Y, Support.NOTHING);
        assertEquals(11 * STEP, x, 1e-9);
    }

    @Test
    void whoIsInTheHoleMayMoveThere() {
        Edge edge = over(holeFromTwoOn(3));
        go(edge, Y, Support.GROUND);
        x = 3;
        go(edge, Y - 2, Support.NOTHING);
        go(edge, Y - 3, Support.GROUND);
        assertEquals(3 + 2 * STEP, x, 1e-9);
    }

    /** It touches the ground of the lake now and then. */
    @Test
    void inTheWaterItGoesOverEveryLedge() {
        Edge edge = over(holeFromTwoOn(5));
        for (int i = 0; i < 20; i++) go(edge, i % 3 == 0 ? Y : Y + 0.1, Support.LIQUID);
        assertEquals(20 * STEP, x, 1e-9);
    }

    @Test
    void outOfTheWaterItTakesCareAgain() {
        Edge edge = over(holeFromTwoOn(5));
        go(edge, Y, Support.LIQUID);
        for (int i = 0; i < 20; i++) go(edge, Y, Support.GROUND);
        assertTrue(x < 2, "stopped at " + x);
    }
}
