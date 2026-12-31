package com.snellefiets.daycreatures.place;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class ShoreTest {

    private static final int RANGE = 4;

    private final DrawnWorld world = new DrawnWorld();

    private double[] nearest(double x, double z) {
        return Shore.nearest(world, new double[] { x, FEET, z }, RANGE);
    }

    @Test
    void theShortestWayOutOfThePond() {
        world.fill(0, FEET - 1, 0, 6, FEET - 1, 6, Kind.LIQUID);
        assertArrayEquals(new double[] { -0.5, FEET, 3.5 }, nearest(1.5, 3.5));
    }

    @Test
    void mudIsNoShore() {
        world.fill(0, FEET - 1, 0, 6, FEET - 1, 6, Kind.LIQUID);
        world.fill(-1, FEET - 1, 0, -1, FEET - 1, 6, Kind.SOFT);
        assertArrayEquals(new double[] { 1.5, FEET, -0.5 }, nearest(1.5, 1.5));
        assertEquals(BlockLook.NOWHERE, Shelter.surface(world, -1, 3));
    }

    @Test
    void noneInTheMiddleOfALake() {
        world.fill(-9, FEET - 1, -9, 9, FEET - 1, 9, Kind.SOFT);
        assertNull(nearest(0.5, 0.5));
    }

    @Test
    void notIntoABush() {
        world.set(0, FEET - 1, 0, Kind.LIQUID);
        world.set(0, FEET, -1, Kind.LEAVES);
        world.set(-1, FEET, 0, Kind.WOOD);
        assertArrayEquals(new double[] { 0.5, FEET, 1.5 }, nearest(0.5, 0.5));
    }

    @Test
    void notThroughAWall() {
        world.fill(-2, FEET, -2, 2, FEET + 2, 2, Kind.SOIL);
        world.fill(-1, FEET, -1, 1, FEET + 2, 1, Kind.FREE);
        world.fill(-1, FEET - 1, -1, 1, FEET - 1, 1, Kind.LIQUID);
        assertNull(nearest(0.5, 0.5));
        world.fill(2, FEET, 0, 2, FEET + 2, 0, Kind.FREE);
        assertArrayEquals(new double[] { 2.5, FEET, 0.5 }, nearest(0.5, 0.5));
    }

    /** Water that lies on the meadow instead of in it. */
    @Test
    void outOfAPuddle() {
        world.fill(-1, FEET, -1, 1, FEET, 1, Kind.LIQUID);
        assertArrayEquals(new double[] { 2.5, FEET, 0.5 }, nearest(1.5, 0.5));
    }

    @Test
    void aCliffIsTooHigh() {
        world.set(0, FEET - 1, 0, Kind.LIQUID);
        world.fill(-RANGE, FEET, -RANGE, -1, FEET + 4, RANGE, Kind.SOIL);
        assertArrayEquals(new double[] { 0.5, FEET, -0.5 }, nearest(0.5, 0.5));
    }
}
