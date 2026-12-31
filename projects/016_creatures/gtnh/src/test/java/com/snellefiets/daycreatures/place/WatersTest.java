package com.snellefiets.daycreatures.place;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static com.snellefiets.daycreatures.DrawnWorld.SOURCE;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.place.Waters.Way;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class WatersTest {

    private static final double SURFACE = FEET - 1 + SOURCE;
    private static final double EAST = 0;

    private final DrawnWorld world = new DrawnWorld();
    private final Waters waters = new Waters(world);

    private double open(double x, Way way) {
        return waters.open(new double[] { x, SURFACE, 0.5 }, EAST, 30, way);
    }

    @Test
    void surfaceAndDepth() {
        world.lake(0, 0, 9, 9, 3);
        assertEquals(SURFACE, waters.onTop(4.5, 4.5));
        assertEquals(SURFACE, waters.surface(4.5, FEET - 3, 4.5), "seen from the ground");
        assertEquals(SURFACE, waters.surface(4.5, FEET + 0.1, 4.5), "seen from right above");
        assertEquals(Waters.NONE, waters.surface(4.5, FEET + 1.1, 4.5));
        assertEquals(Waters.NONE, waters.onTop(-0.5, 4.5));
        assertEquals(2 + SOURCE, waters.depth(4.5, SURFACE, 4.5), 1e-9);
    }

    @Test
    void oilIsNoWater() {
        world.fill(0, FEET - 3, 0, 9, FEET - 1, 9, Kind.LIQUID);
        assertEquals(Waters.NONE, waters.onTop(4.5, 4.5));
        assertNull(waters.nearest(new double[] { -2, FEET, 4 }, 8));
    }

    @Test
    void aPuddleCarriesNobody() {
        world.pour(0, FEET - 1, 0, 0.5);
        assertFalse(waters.isSwimmable(0.5, waters.onTop(0.5, 0.5), 0.5));
        world.pour(0, FEET - 2, 0, SOURCE);
        assertTrue(waters.isSwimmable(0.5, waters.onTop(0.5, 0.5), 0.5));
    }

    @Test
    void treesOverTheWaterDoNotMatter() {
        world.lake(0, 0, 9, 9, 2);
        world.fill(0, FEET + 3, 0, 9, FEET + 4, 9, Kind.LEAVES);
        assertEquals(SURFACE, waters.onTop(4.5, 4.5));
    }

    @Test
    void openUpToTheBank() {
        world.lake(0, 0, 9, 0, 2);
        assertEquals(9, open(0.5, Way.SURFACE));
        world.set(6, FEET - 1, 0, Kind.SOLID);
        assertEquals(5, open(0.5, Way.SURFACE));
        assertEquals(5, open(0.5, Way.UNDER_WATER));
    }

    @Test
    void underTheIceItOnlyDives() {
        world.lake(0, 0, 19, 0, 3);
        world.fill(4, FEET, 0, 8, FEET, 0, Kind.SOLID);
        assertEquals(3, open(0.5, Way.SURFACE));
        assertEquals(19, open(0.5, Way.UNDER_WATER));
        assertEquals(2.5, open(6.5, Way.TO_THE_NEXT_AIR));
        world.fill(4, FEET, 0, 19, FEET, 0, Kind.SOLID);
        assertEquals(3, open(0.5, Way.UNDER_WATER), "back to where there is air");
        assertEquals(0, open(6.5, Way.TO_THE_NEXT_AIR));
    }

    @Test
    void aroundLilyPads() {
        world.lake(0, 0, 9, 0, 2);
        world.lilyPads.add("5 " + FEET + " 0");
        assertEquals(4, open(0.5, Way.SURFACE));
        assertEquals(9, open(0.5, Way.UNDER_WATER));
    }

    @Test
    void notUpOrDownAWaterfall() {
        world.lake(0, 0, 4, 0, 2);
        for (int x = 5; x <= 9; x++) for (int y = FEET - 2; y <= FEET + 3; y++) world.pour(x, y, 0, SOURCE);
        assertEquals(4, open(0.5, Way.UNDER_WATER));
    }

    @Test
    void theClosestWater() {
        world.lake(5, -9, 9, 9, 2);
        world.lake(-9, 0, -8, 0, 2);
        assertArrayEquals(new double[] { 5.5, SURFACE, 0.5 }, waters.nearest(new double[] { 0.5, FEET, 0.5 }, 12));
        assertNull(waters.nearest(new double[] { 0.5, FEET, 0.5 }, 3));
        assertNull(waters.nearest(new double[] { 0.5, FEET + 6, 0.5 }, 12), "far below a cliff");
    }

    @Test
    void theBankIsTheLastPlaceOnLand() {
        world.lake(5, -9, 9, 9, 2);
        double[] feet = { 0.5, FEET, 0.5 };
        assertArrayEquals(new double[] { 4.5, 0.5 }, waters.bank(feet, waters.nearest(feet, 12)));
        double[] atTheEdge = { 4.9, FEET, 0.5 };
        assertArrayEquals(new double[] { 4.9, 0.5 }, waters.bank(atTheEdge, waters.nearest(atTheEdge, 12)));
    }

    @Test
    void stillWaterDoesNotPull() {
        world.lake(0, 0, 9, 9, 2);
        assertArrayEquals(new double[] { 0, 0 }, waters.current(4.5, SURFACE, 4.5));
        for (int x = 0; x <= 9; x++) for (int z = 0; z <= 9; z++) world.pour(x, FEET - 1, z, SOURCE - x * 0.05);
        double[] current = waters.current(4.5, FEET - 1 + SOURCE - 0.2, 4.5);
        assertEquals(0.1, current[0], 1e-9);
        assertEquals(0, current[1], 1e-9);
    }

    @Test
    void shareOfAnArea() {
        assertEquals(0, Meadow.water(world, 0, 0));
        world.lake(-28, -28, -1, 28, 2);
        assertEquals(0.5F, Meadow.water(world, 0, 0));
        world.fill(-28, FEET - 2, -28, -1, FEET - 2, 28, Kind.SOIL);
        assertEquals(0, Meadow.water(world, 0, 0), "too shallow");
    }
}
