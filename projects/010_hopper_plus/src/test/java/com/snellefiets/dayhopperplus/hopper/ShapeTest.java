package com.snellefiets.dayhopperplus.hopper;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** All 30 pairs of input and output. */
class ShapeTest {

    private static final int[] AXIS = { 1, 1, 2, 2, 0, 0 };

    static Stream<Arguments> pairs() {
        return IntStream.range(0, 36)
            .filter(i -> i / 6 != i % 6)
            .mapToObj(i -> Arguments.of(i / 6, i % 6));
    }

    @Test
    void thereAreThirty() {
        assertEquals(30, pairs().count());
    }

    @ParameterizedTest
    @MethodSource("pairs")
    void everythingIsInsideTheBlockAndNotEmpty(int input, int output) {
        for (double[][] parts : new double[][][] { visible(input, output), collision(input, output),
            inPixels(Shape.floor(input), Shape.rim(output)) }) {
            for (double[] q : parts) {
                for (int i = 0; i < 3; i++) {
                    assertTrue(q[i] >= 0 && q[i] < q[i + 3] && q[i + 3] <= 16, input + " to " + output);
                }
            }
        }
    }

    @ParameterizedTest
    @MethodSource("pairs")
    void openingAtTheInputIsTwelveWide(int input, int output) {
        assertArrayEquals(new double[] { 2, 14, 2, 14 }, atSide(input, collision(input, output)[0]));
    }

    @ParameterizedTest
    @MethodSource("pairs")
    void spoutIsCenteredAtTheOutput(int input, int output) {
        assertArrayEquals(new double[] { 6, 10, 6, 10 }, atSide(output, collision(input, output)[2]));
    }

    /** The light rim is exactly the last pixel of the spout, the rest is drawn dark. */
    @ParameterizedTest
    @MethodSource("pairs")
    void rimIsTheLastPixelAtTheOutput(int input, int output) {
        double[] rim = inPixels(Shape.rim(output))[0];
        double[] dark = visible(input, output)[5];
        double[] whole = collision(input, output)[2];
        assertArrayEquals(new double[] { 6, 10, 6, 10 }, atSide(output, rim));
        assertEquals(4 * 4, volume(rim));
        assertEquals(0, overlap(rim, dark));
        assertEquals(volume(whole), volume(rim) + volume(dark));
    }

    @ParameterizedTest
    @MethodSource("pairs")
    void partsTouchAndDoNotOverlap(int input, int output) {
        double[][] collisionBoxes = collision(input, output);
        assertTrue(touches(collisionBoxes[0], collisionBoxes[1]), "opening and middle");
        assertTrue(touches(collisionBoxes[1], collisionBoxes[2]), "middle and spout");
        double[][] visibleBoxes = visible(input, output);
        for (int i = 0; i < 5; i++) {
            for (int j = i + 1; j < 5; j++) {
                assertEquals(0, overlap(visibleBoxes[i], visibleBoxes[j]));
            }
        }
    }

    /** Together the four walls are the opening without the hole of 8 by 8. */
    @ParameterizedTest
    @MethodSource("pairs")
    void wallsLeaveTheHoleFree(int input, int output) {
        double sum = 0;
        double[][] visibleBoxes = visible(input, output);
        for (int i = 0; i < 4; i++) {
            sum += volume(visibleBoxes[i]);
            assertEquals(volume(visibleBoxes[i]), overlap(visibleBoxes[i], collision(input, output)[0]));
        }
        assertEquals((12 * 12 - 8 * 8) * 6, sum);
    }

    private static double[][] visible(int input, int output) {
        return inPixels(Shape.visibleBoxes(input, output));
    }

    private static double[][] collision(int input, int output) {
        return inPixels(Shape.collisionBoxes(input, output));
    }

    private static double[][] inPixels(double[]... boxes) {
        return Stream.of(boxes)
            .map(
                box -> DoubleStream.of(box)
                    .map(value -> value * 16)
                    .toArray())
            .toArray(double[][]::new);
    }

    /** Checks that the box reaches up to this side, and returns its area on it. */
    private static double[] atSide(int side, double[] q) {
        int axis = AXIS[side];
        assertEquals((side & 1) == 1 ? 16 : 0, (side & 1) == 1 ? q[axis + 3] : q[axis]);
        int a = (axis + 1) % 3;
        int b = (axis + 2) % 3;
        return new double[] { q[a], q[a + 3], q[b], q[b + 3] };
    }

    private static boolean touches(double[] p, double[] q) {
        int flush = 0;
        for (int i = 0; i < 3; i++) {
            double length = Math.min(p[i + 3], q[i + 3]) - Math.max(p[i], q[i]);
            if (length < 0) return false;
            if (length == 0) flush++;
        }
        return flush == 1;
    }

    private static double overlap(double[] p, double[] q) {
        double volume = 1;
        for (int i = 0; i < 3; i++) {
            volume *= Math.max(0, Math.min(p[i + 3], q[i + 3]) - Math.max(p[i], q[i]));
        }
        return volume;
    }

    private static double volume(double[] q) {
        return overlap(q, q);
    }
}
