package com.snellefiets.daycreatures.bird;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class FlightPlannerTest {

    private static final int FEET = DrawnWorld.FEET;
    private static final double LOOK_EVERY = 0.1;

    /** Walls, towers, trees and holes, and nothing at all beyond the border. */
    private static final class Hills implements BlockLook {

        private static final int BORDER = 90;

        private final long seed;

        Hills(long seed) {
            this.seed = seed;
        }

        private int hash(int x, int z) {
            long mixed = (seed * 31 + x) * 73428767L ^ (seed * 17 + z) * 912931L;
            mixed = (mixed ^ mixed >>> 17) * 0x5851F42D4C957F2DL;
            return (int) (mixed >>> 33);
        }

        @Override
        public boolean isGrass(int x, int y, int z) {
            return false;
        }

        @Override
        public Kind kind(int x, int y, int z) {
            if (!loaded(x, z)) return Kind.UNKNOWN;
            return y <= top(x, z) ? Kind.SOLID : Kind.FREE;
        }

        @Override
        public int top(int x, int z) {
            if (!loaded(x, z)) return NOWHERE;
            int slope = 60 + (int) (8 * Math.sin((x + seed) / 9.0) + 6 * Math.cos(z / 7.0));
            int chance = hash(x, z) % 100;
            if (chance < 4) return slope + 4 + hash(z, x) % 40;
            return chance < 12 ? slope + 1 : slope;
        }

        @Override
        public boolean loaded(int x, int z) {
            return Math.abs(x) <= BORDER && Math.abs(z) <= BORDER;
        }
    }

    /** Along the whole way nothing of the bird may be inside a block. */
    private static void assertFree(BlockLook look, BirdKind kind, FlightPath path) {
        double half = kind.width / 2;
        for (double d = 0; d <= path.length(); d += LOOK_EVERY) {
            double[] at = path.at(d);
            for (double x : new double[] { at[0] - half, at[0] + half }) {
                for (double z : new double[] { at[2] - half, at[2] + half }) {
                    int top = look.top((int) Math.floor(x), (int) Math.floor(z));
                    assertTrue(at[1] >= top + 1 - 1e-6, kind + " at " + x + " " + at[1] + " " + z + ", top " + top);
                }
            }
        }
    }

    private static double[] onTop(BlockLook look, int x, int z) {
        return new double[] { x + 0.5, look.top(x, z) + 1, z + 0.5 };
    }

    @Test
    void neverThroughABlockInAThousandLandscapes() {
        Random random = new Random(3);
        for (int i = 0; i < 1000; i++) {
            Hills hills = new Hills(i);
            BirdKind kind = BirdKind.values()[i % BirdKind.values().length];
            double[] from = onTop(hills, random.nextInt(161) - 80, random.nextInt(161) - 80);
            double[] to = onTop(hills, random.nextInt(161) - 80, random.nextInt(161) - 80);
            FlightPath path = FlightPlanner.plan(hills, kind, from, to);
            assertNotNull(path);
            assertFalse(path.isCut());
            assertFree(hills, kind, path);
            assertEquals(0, distance(from, path.at(0)), 1e-9);
            assertEquals(0, distance(to, path.at(path.length())), 1e-9);
        }
    }

    private static double distance(double[] a, double[] b) {
        return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) + Math.abs(a[2] - b[2]);
    }

    @Test
    void neverJumpsAlongTheWay() {
        Hills hills = new Hills(7);
        FlightPath path = FlightPlanner.plan(hills, BirdKind.CROW, onTop(hills, -60, 10), onTop(hills, 60, -20));
        for (double d = 0; d < path.length(); d += LOOK_EVERY) {
            assertTrue(distance(path.at(d), path.at(d + LOOK_EVERY)) <= LOOK_EVERY * 1.8);
        }
    }

    @Test
    void endsWhereTheLoadedWorldEnds() {
        Hills hills = new Hills(1);
        FlightPath path = FlightPlanner.plan(hills, BirdKind.CROW, onTop(hills, 60, 0), new double[] { 200, 100, 0 });
        assertTrue(path.isCut());
        double[] end = path.at(path.length());
        assertTrue(end[0] > 80 && end[0] + BirdKind.CROW.width / 2 < Hills.BORDER + 1, "ends at " + end[0]);
        assertFree(hills, BirdKind.CROW, path);
    }

    @Test
    void overAHouseAndDownBesideIt() {
        DrawnWorld world = new DrawnWorld();
        world.fill(5, FEET, -5, 10, FEET + 6, 5, Kind.SOLID);
        double[] from = { 0.5, FEET, 0.5 };
        FlightPath path = FlightPlanner.plan(world, BirdKind.ROBIN, from, new double[] { 11.5, FEET, 0.5 });
        assertFree(world, BirdKind.ROBIN, path);
        assertTrue(path.length() > 20);
    }

    @Test
    void lowOnAShortHop() {
        FlightPath path = FlightPlanner
            .plan(new DrawnWorld(), BirdKind.CROW, new double[] { 0.5, FEET, 0.5 }, new double[] { 3.5, FEET, 0.5 });
        assertTrue(path.length() < 3.6, "length " + path.length());
    }

    @Test
    void notFromUnderARoofNorIntoAHouse() {
        DrawnWorld world = new DrawnWorld();
        world.fill(-3, FEET + 3, -3, 3, FEET + 3, 3, Kind.SOLID);
        double[] inside = { 0.5, FEET, 0.5 };
        double[] outside = { 10.5, FEET, 0.5 };
        assertNull(FlightPlanner.plan(world, BirdKind.ROBIN, inside, outside));
        assertNull(FlightPlanner.plan(world, BirdKind.ROBIN, outside, inside));
    }

    @Test
    void outOfTheLeavesAndOutOfABlockPutOnTopOfIt() {
        DrawnWorld world = new DrawnWorld().oak(0, 0, 5);
        double[] away = { 10.5, FEET, 0.5 };
        assertNotNull(FlightPlanner.plan(world, BirdKind.ROBIN, new double[] { 1.5, FEET + 4, 0.5 }, away));
        world.set(5, FEET, 5, Kind.SOLID);
        assertNotNull(FlightPlanner.plan(world, BirdKind.ROBIN, new double[] { 5.5, FEET, 5.5 }, away));
    }

    @Test
    void noticesANewWall() {
        DrawnWorld world = new DrawnWorld();
        double[] from = { 0.5, FEET, 0.5 };
        FlightPath path = FlightPlanner.plan(world, BirdKind.ROBIN, from, new double[] { 20.5, FEET, 0.5 });
        assertFalse(path.isBlocked(world, 6, BirdKind.ROBIN.width / 2));
        world.fill(8, FEET, -3, 8, FEET + 9, 3, Kind.SOLID);
        assertTrue(path.isBlocked(world, 6, BirdKind.ROBIN.width / 2));
    }

    @Test
    void nowhereIfNothingIsLoaded() {
        DrawnWorld world = new DrawnWorld();
        world.unloaded = true;
        assertNull(
            FlightPlanner.plan(world, BirdKind.ROBIN, new double[] { 0.5, FEET, 0.5 }, new double[] { 9, FEET, 0 }));
    }
}
