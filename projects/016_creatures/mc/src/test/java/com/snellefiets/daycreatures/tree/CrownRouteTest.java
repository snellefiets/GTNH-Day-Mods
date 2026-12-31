package com.snellefiets.daycreatures.tree;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;
import com.snellefiets.daycreatures.tree.CrownRoute.Spot;

class CrownRouteTest {

    /** Two oaks in a row with this many free blocks between their crowns, the second one this much higher. */
    private static List<Spot> route(DrawnWorld world, int gap, int higher) {
        int x = 5 + gap;
        world.oak(0, 0, 6)
            .oak(x, 0, 6 + higher);
        return CrownRoute.find(world, 0, FEET + 7, 0, x, FEET + 7 + higher, 0);
    }

    private static int leaps(List<Spot> way) {
        int leaps = 0;
        for (Spot spot : way) if (spot.leap) leaps++;
        return leaps;
    }

    @Test
    void crownsThatTouch() {
        List<Spot> way = route(new DrawnWorld(), 0, 0);
        assertNotNull(way);
        assertEquals(0, leaps(way));
        Spot last = way.get(way.size() - 1);
        assertEquals(5, last.x);
        assertEquals(FEET + 7, last.y);
    }

    @Test
    void gaps() {
        for (int gap = 1; gap <= 3; gap++) {
            List<Spot> way = route(new DrawnWorld(), gap, 0);
            assertNotNull(way, "gap of " + gap);
            assertEquals(1, leaps(way), "gap of " + gap);
        }
        for (int gap = 4; gap <= 6; gap++) assertNull(route(new DrawnWorld(), gap, 0), "gap of " + gap);
    }

    @Test
    void diagonalGapsAreMeasuredInBlocks() {
        DrawnWorld world = new DrawnWorld().oak(0, 0, 6)
            .oak(7, 7, 6);
        assertNotNull(CrownRoute.find(world, 0, FEET + 7, 0, 7, FEET + 7, 7), "2 columns, 2.8 blocks");
        world = new DrawnWorld().oak(0, 0, 6)
            .oak(8, 8, 6);
        assertNull(CrownRoute.find(world, 0, FEET + 7, 0, 8, FEET + 7, 8), "3 columns, 4.2 blocks");
    }

    @Test
    void higherAndLower() {
        assertNotNull(route(new DrawnWorld(), 2, 2), "the lower leaves of the higher crown are in reach");
        assertNotNull(route(new DrawnWorld(), 2, -2));
        assertNull(route(new DrawnWorld(), 2, 9));
    }

    @Test
    void wallInBetween() {
        DrawnWorld world = new DrawnWorld();
        world.fill(4, FEET, -5, 4, FEET + 12, 5, Kind.SOLID);
        assertNull(route(world, 3, 0));
        world = new DrawnWorld();
        world.fill(4, FEET, -5, 4, FEET + 3, 5, Kind.SOLID);
        assertNotNull(route(world, 3, 0), "a low wall does not matter");
    }

    @Test
    void aLeapAtAnAngleDoesNotBrushALog() {
        DrawnWorld world = new DrawnWorld();
        world.set(0, FEET + 5, 0, Kind.LEAVES);
        world.set(4, FEET + 5, 1, Kind.LEAVES);
        assertEquals(1, leaps(CrownRoute.find(world, 0, FEET + 6, 0, 4, FEET + 6, 1)));
        // The way leads through this column for less than half a block
        world.fill(2, FEET, 0, 2, FEET + 9, 0, Kind.WOOD);
        assertNull(CrownRoute.find(world, 0, FEET + 6, 0, 4, FEET + 6, 1));
    }

    @Test
    void everyStepIsShortAndNothingGoesThroughWood() {
        DrawnWorld world = new DrawnWorld();
        List<Spot> way = route(world, 3, 1);
        int x = 0;
        int y = FEET + 7;
        for (Spot spot : way) {
            assertTrue(
                world.kind(spot.x, spot.y, spot.z)
                    .passable());
            if (!spot.leap) assertTrue(Math.abs(spot.x - x) + Math.abs(spot.y - y) <= 2);
            assertFalse(spot.leap && spot.x - x > 4);
            x = spot.x;
            y = spot.y;
        }
    }

    @Test
    void neverCutsTheEdgeOfALog() {
        // From the bare top of one trunk down into the leaves, and up onto the next one
        DrawnWorld world = new DrawnWorld();
        world.fill(1, FEET + 3, 0, 5, FEET + 4, 0, Kind.LEAVES);
        world.fill(0, FEET, 0, 0, FEET + 5, 0, Kind.WOOD);
        world.fill(6, FEET, 0, 6, FEET + 5, 0, Kind.WOOD);
        List<Spot> way = CrownRoute.find(world, 0, FEET + 6, 0, 6, FEET + 6, 0);
        assertNotNull(way);
        double x = 0;
        double y = FEET + 6;
        for (Spot spot : way) {
            assertFalse(spot.leap);
            for (double t = 0; t <= 1; t += 0.05) {
                int cellX = (int) Math.floor(x + 0.5 + (spot.x - x) * t);
                int cellY = (int) Math.floor(y + (spot.y - y) * t + 0.17);
                assertTrue(
                    world.kind(cellX, cellY, 0)
                        .passable(),
                    "at " + cellX + " " + cellY);
            }
            x = spot.x;
            y = spot.y;
        }
        assertEquals(6, x);
        assertEquals(FEET + 6, y);
    }
}
