package com.snellefiets.daywaterflows.displacement;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.flow.FlowRules;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.TestWorld;

class RoomSearchTest {

    private static final int WALL = IRuleWorld.WALL;
    private static final int FULL = IRuleWorld.FULL;

    private final FlowRules rules = new FlowRules(2, 4, 8);
    private final RoomSearch roomSearch = new RoomSearch(200);

    /** Replaces the block with stone and lets its contents give way. */
    private int placeStone(TestWorld world, int x, int y, int z) {
        int steps = world.level(x, y, z);
        world.set(x, y, z, WALL);
        return roomSearch.spread(world, x, y, z, steps, true);
    }

    private static int[] column(TestWorld world, int x, int z) {
        int[] levels = new int[world.height];
        for (int y = 0; y < world.height; y++) {
            levels[y] = world.level(x, y, z);
        }
        return levels;
    }

    /** Full 2x2 basin, the rim one block higher than the water. */
    @Test
    void stoneInTheBasin() {
        TestWorld world = new TestWorld(2, 3, 2);
        world.fill(0, 1, FULL);
        assertEquals(0, placeStone(world, 0, 0, 0));
        world.untilCalm(rules, 1000);
        assertEquals(32, world.sum());
        for (int x = 0; x < 2; x++) {
            for (int z = 0; z < 2; z++) {
                assertArrayEquals(new int[] { x + z == 0 ? WALL : FULL, 2, 0 }, column(world, x, z));
            }
        }
    }

    /** There is no room. Only when the stone is gone again, everything fits back. */
    @Test
    void fullCave() {
        TestWorld world = new TestWorld(3, 3, 3);
        world.fill(0, 3, FULL);
        assertEquals(FULL, placeStone(world, 1, 1, 1));
        assertEquals(26 * FULL, world.sum());
        assertFalse(RoomSearch.hasRoom(world, 1, 1, 1, true));
        world.set(1, 1, 1, 0);
        assertTrue(RoomSearch.hasRoom(world, 1, 1, 1, true));
        assertEquals(0, roomSearch.spread(world, 1, 1, 1, FULL, true));
        assertEquals(27 * FULL, world.sum());
    }

    /**
     * Also if the water was faster. Then everything is full there, and it is missing at the very top, here four blocks
     * higher.
     */
    @Test
    void fullCaveRefilled() {
        TestWorld world = new TestWorld(3, 6, 3);
        world.fill(0, 6, FULL);
        assertEquals(FULL, placeStone(world, 1, 1, 1));
        world.set(1, 1, 1, 0);
        world.wake(1, 2, 1);
        world.untilCalm(rules, 1000);
        assertEquals(FULL, world.level(1, 1, 1));
        assertEquals(FULL, world.level(1, 2, 1));
        assertTrue(RoomSearch.hasRoom(world, 1, 1, 1, true));
        assertEquals(0, roomSearch.spread(world, 1, 1, 1, FULL, true));
        assertEquals(6 * 9 * FULL, world.sum());
    }

    /** A full shaft with a lid. Only what may rise comes out as soon as the lid is gone. */
    @Test
    void lidOff() {
        TestWorld world = new TestWorld(1, 5, 1);
        world.fill(0, 3, FULL);
        world.set(0, 3, 0, WALL);
        assertEquals(5, roomSearch.spread(world, 0, 0, 0, 5, true));
        world.set(0, 3, 0, 0);
        assertFalse(RoomSearch.hasRoom(world, 0, 0, 0, false));
        assertEquals(5, roomSearch.spread(world, 0, 0, 0, 5, false));
        assertTrue(RoomSearch.hasRoom(world, 0, 0, 0, true));
        assertEquals(0, roomSearch.spread(world, 0, 0, 0, 5, true));
        assertArrayEquals(new int[] { FULL, FULL, FULL, 5, 0 }, column(world, 0, 0));
    }

    /** The lake is deeper than the search reaches. Because it starts at the top, it finds room anyway. */
    @Test
    void muchAtOnceInTheDeep() {
        TestWorld world = new TestWorld(9, 30, 9);
        world.fill(0, 28, FULL);
        assertEquals(0, roomSearch.spread(world, 4, 0, 4, 20 * FULL, true));
        assertEquals((28 * 81 + 20) * FULL, world.sum());
    }

    /** First what is partial above it becomes full, then a new layer comes. */
    @Test
    void theLevelRises() {
        TestWorld world = new TestWorld(1, 6, 1);
        int[] before = { FULL, FULL, FULL, 5, 0, 0 };
        for (int y = 0; y < 6; y++) {
            world.set(0, y, 0, before[y]);
        }
        assertEquals(0, placeStone(world, 0, 0, 0));
        assertArrayEquals(new int[] { WALL, FULL, FULL, FULL, 5, 0 }, column(world, 0, 0));
        // More than one block full works too
        assertEquals(2, roomSearch.spread(world, 0, 0, 0, 13, true));
        assertArrayEquals(new int[] { WALL, FULL, FULL, FULL, FULL, FULL }, column(world, 0, 0));
    }

    /** If the surface is partial, the blocks beside it take the rest. Nothing settles on top of it. */
    @Test
    void partialSurface() {
        TestWorld world = new TestWorld(3, 3, 3);
        world.fill(0, 1, FULL);
        world.fill(1, 2, 5);
        assertEquals(0, placeStone(world, 1, 0, 1));
        assertArrayEquals(new int[] { WALL, FULL, 0 }, column(world, 1, 1));
        assertEquals((8 + 9) * FULL - 9 * 3 + FULL, world.sum());
        assertEquals(0, layer(world, 2));
    }

    /** The same deep in a lake, the surface is further up than the blocks right around the stone. */
    @Test
    void partialSurfaceFarAbove() {
        TestWorld world = new TestWorld(9, 9, 9);
        world.fill(0, 7, FULL);
        world.fill(7, 8, 5);
        long before = world.sum();
        assertEquals(0, placeStone(world, 4, 0, 4));
        assertEquals(before, world.sum());
        assertEquals(81 * 5 + FULL, layer(world, 7));
        assertEquals(0, layer(world, 8));
    }

    private static int layer(TestWorld world, int y) {
        int sum = 0;
        for (int x = 0; x < world.width; x++) {
            for (int z = 0; z < world.depth; z++) {
                sum += Math.max(0, world.level(x, y, z));
            }
        }
        return sum;
    }

    /** A 5 x 5 x 5 block of water, the stone goes in the middle. */
    private static TestWorld water(int level) {
        TestWorld world = new TestWorld(5, 5, 5);
        world.fill(0, 5, level);
        return world;
    }

    /** Straight down first, even if there is room everywhere else too. */
    @Test
    void straightDownFirst() {
        TestWorld world = water(4);
        world.set(2, 1, 2, 0);
        world.set(2, 2, 2, FULL);
        assertEquals(0, placeStone(world, 2, 2, 2));
        assertArrayEquals(new int[] { 4, FULL, WALL, 4, 4 }, column(world, 2, 2));
        assertEquals(24 * 4, layer(world, 2));
        assertEquals(25 * 4, layer(world, 3));
    }

    /** Then the rest of the layer below, the sides before the corners. */
    @Test
    void thenTheLayerBelow() {
        for (int[] below : new int[][] { { 1, 2 }, { 3, 2 }, { 2, 1 }, { 2, 3 }, { 1, 1 }, { 3, 3 }, { 1, 3 },
            { 3, 1 } }) {
            TestWorld world = water(4);
            for (int x = 1; x < 4; x++) {
                for (int z = 1; z < 4; z++) {
                    world.set(x, 1, z, FULL);
                }
            }
            world.set(below[0], 1, below[1], 0);
            world.set(2, 2, 2, FULL);
            assertEquals(0, placeStone(world, 2, 2, 2));
            assertEquals(FULL, world.level(below[0], 1, below[1]));
            assertEquals(24 * 4, layer(world, 2));
            assertEquals(25 * 4, layer(world, 3));
        }
        TestWorld world = water(FULL);
        world.set(1, 1, 1, 0);
        world.set(1, 1, 2, 0);
        placeStone(world, 2, 2, 2);
        assertEquals(FULL, world.level(1, 1, 2));
        assertEquals(0, world.level(1, 1, 1));
    }

    /** Below everything is full, beside it 7/8. All eight around it take one step each. */
    @Test
    void thenBesideIt() {
        TestWorld world = new TestWorld(5, 5, 5);
        world.fill(0, 2, FULL);
        world.fill(2, 3, 7);
        world.set(2, 2, 2, FULL);
        assertEquals(0, placeStone(world, 2, 2, 2));
        for (int x = 1; x < 4; x++) {
            for (int z = 1; z < 4; z++) {
                assertEquals(x == 2 && z == 2 ? WALL : FULL, world.level(x, 2, z));
            }
        }
        assertEquals(24 * 7 + FULL, layer(world, 2));
        assertEquals(0, layer(world, 3));
    }

    /** Only then the layer above, straight above the stone first. */
    @Test
    void thenAboveIt() {
        TestWorld world = new TestWorld(5, 5, 5);
        world.fill(0, 3, FULL);
        assertEquals(0, placeStone(world, 2, 2, 2));
        assertEquals(24 * FULL, layer(world, 2));
        assertEquals(FULL, world.level(2, 3, 2));
        assertEquals(FULL, layer(world, 3));
        // Straight above it is solid: one block beside that
        world.fill(3, 4, 0);
        world.set(2, 3, 2, WALL);
        assertEquals(0, roomSearch.spread(world, 2, 2, 2, FULL, true));
        assertEquals(FULL, layer(world, 3));
        assertEquals(0, layer(world, 4));
    }

    /** Around it everything is full. Further away the lower place wins, even if the other is as near. */
    @Test
    void thenFurtherAway() {
        TestWorld world = new TestWorld(9, 9, 9);
        world.fill(0, 9, FULL);
        world.set(4, 2, 4, 0);
        world.set(6, 4, 4, 0);
        world.set(4, 6, 4, 0);
        assertEquals(0, placeStone(world, 4, 4, 4));
        assertEquals(FULL, world.level(4, 2, 4));
        assertEquals(0, placeStone(world, 4, 4, 3));
        assertEquals(FULL, world.level(6, 4, 4));
        assertEquals(0, placeStone(world, 4, 4, 5));
        assertEquals(FULL, world.level(4, 6, 4));
        assertEquals(FULL, placeStone(world, 3, 4, 4));
    }

    /** Diagonally below there is a cave, but the way there is solid. Nothing gets in. */
    @Test
    void notThroughASolidEdge() {
        TestWorld world = new TestWorld(3, 3, 3);
        world.fill(0, 3, WALL);
        world.set(1, 1, 1, FULL);
        world.set(0, 0, 1, 0);
        assertEquals(FULL, placeStone(world, 1, 1, 1));
        assertEquals(0, world.level(0, 0, 1));
        // With one of the two blocks in between open it does
        world.set(0, 1, 1, 0);
        assertEquals(0, roomSearch.spread(world, 1, 1, 1, FULL, true));
        assertEquals(FULL, world.level(0, 0, 1));
    }

    /** The nearest room first. No tower and no long snake appears. */
    @Test
    void muchSpreadsAllAround() {
        TestWorld world = new TestWorld(9, 6, 9);
        world.fill(0, 1, FULL);
        assertEquals(0, roomSearch.spread(world, 4, 0, 4, 5 * FULL, true));
        assertArrayEquals(new int[] { FULL, FULL, 0, 0, 0, 0 }, column(world, 4, 4));
        for (int[] beside : new int[][] { { 3, 4 }, { 5, 4 }, { 4, 3 }, { 4, 5 } }) {
            assertEquals(FULL, world.level(beside[0], 1, beside[1]));
        }
        world.fill(1, 6, 0);
        assertEquals(0, roomSearch.spread(world, 4, 0, 4, 12 * FULL, true));
        assertArrayEquals(new int[] { FULL, FULL, FULL, 0, 0, 0 }, column(world, 4, 4));
    }

    /** Under a ceiling it goes sideways, up to the next open spot. */
    @Test
    void underTheCeiling() {
        TestWorld world = new TestWorld(4, 2, 1);
        world.fill(0, 1, FULL);
        world.fill(1, 2, WALL);
        world.set(3, 1, 0, 0);
        assertEquals(0, placeStone(world, 0, 0, 0));
        assertEquals(FULL, world.level(3, 1, 0));
    }

    /** The shaft is full, only at the very top beside it something is missing. */
    @Test
    void roomBesideTheUpperEnd() {
        TestWorld world = new TestWorld(2, 4, 1);
        world.fill(0, 4, FULL);
        assertFalse(RoomSearch.hasRoom(world, 0, 0, 0, true));
        world.set(1, 3, 0, 3);
        assertTrue(RoomSearch.hasRoom(world, 0, 0, 0, true));
        assertFalse(RoomSearch.hasRoom(world, 0, 0, 0, false));
        assertEquals(1, roomSearch.spread(world, 0, 0, 0, 6, true));
        assertEquals(8 * FULL, world.sum());
    }

    /** Everything around is solid, only the place itself is free. */
    @Test
    void roomOnlyAtTheSpotItself() {
        TestWorld world = new TestWorld(1, 1, 1);
        assertTrue(RoomSearch.hasRoom(world, 0, 0, 0, true) && RoomSearch.hasRoom(world, 0, 0, 0, false));
        assertEquals(2, roomSearch.spread(world, 0, 0, 0, 10, false));
        assertFalse(RoomSearch.hasRoom(world, 0, 0, 0, true) || RoomSearch.hasRoom(world, 0, 0, 0, false));
    }

    /** Two caves only touch at an edge. Nothing jumps across there. */
    @Test
    void solidCorner() {
        TestWorld world = new TestWorld(2, 1, 2);
        world.fill(0, 1, WALL);
        world.set(1, 0, 1, 0);
        assertEquals(FULL, roomSearch.spread(world, 0, 0, 0, FULL, true));
        assertFalse(RoomSearch.hasRoom(world, 0, 0, 0, true));
        assertEquals(0, world.level(1, 0, 1));
    }

    /** Beside the place there are four full blocks, the fifth is free. Nobody searches further than allowed. */
    @Test
    void onlyAsFarAsAllowed() {
        TestWorld world = new TestWorld(7, 1, 1);
        world.fill(0, 1, FULL);
        world.set(0, 0, 0, WALL);
        world.set(5, 0, 0, 0);
        world.set(6, 0, 0, 0);
        assertEquals(FULL, new RoomSearch(0).spread(world, 0, 0, 0, FULL, true));
        assertEquals(FULL, new RoomSearch(4).spread(world, 0, 0, 0, FULL, true));
        assertEquals(0, new RoomSearch(5).spread(world, 0, 0, 0, FULL, true));
        assertEquals(FULL, world.level(5, 0, 0));
        assertEquals(0, world.level(6, 0, 0));
    }

    /**
     * A machine refills its basin, it is open at the top. The old contents give way to the side. If everything is full,
     * they wait instead of running over the rim.
     */
    @Test
    void refilledBasin() {
        TestWorld world = new TestWorld(3, 2, 3);
        world.fill(0, 1, 5);
        long sum = world.sum();
        int leftover = 0;
        for (int x = 0; x < 3; x++) {
            for (int z = 0; z < 3; z++) {
                int oldLevel = world.level(x, 0, z);
                if (oldLevel < FULL) {
                    world.set(x, 0, z, FULL);
                    sum += FULL;
                    leftover += roomSearch.spread(world, x, 0, z, oldLevel, false);
                }
            }
        }
        assertEquals(9 * FULL, world.sum());
        assertEquals(sum, world.sum() + leftover);
        assertTrue(leftover > 0);
        for (int x = 0; x < 3; x++) {
            for (int z = 0; z < 3; z++) {
                assertEquals(0, world.level(x, 1, z));
                assertFalse(RoomSearch.hasRoom(world, x, 0, z, false));
            }
        }
        // If the basin runs out, the leftover comes out too
        world.set(1, 0, 2, 3);
        assertTrue(RoomSearch.hasRoom(world, 1, 0, 1, false));
        assertEquals(0, roomSearch.spread(world, 1, 0, 1, 5, false));
        assertEquals(FULL, world.level(1, 0, 2));
    }

    /** Whoever pours something out here makes the level rise, though, even if the block is already full. */
    @Test
    void pouredOutAlwaysRises() {
        TestWorld world = new TestWorld(3, 2, 3);
        world.fill(0, 1, FULL);
        assertEquals(0, roomSearch.spread(world, 1, 0, 1, FULL, true));
        assertEquals(FULL, world.level(1, 1, 1));
        assertEquals(10 * FULL, world.sum());
    }

    /** Either everything fits or nothing, and looking changes nothing. */
    @Test
    void onlyLooking() {
        TestWorld world = new TestWorld(3, 3, 3);
        world.fill(0, 3, FULL);
        assertFalse(roomSearch.fits(world, 1, 1, 1, 1));
        world.set(0, 2, 0, 1);
        int[] before = world.all();
        assertTrue(roomSearch.fits(world, 1, 1, 1, 7));
        assertFalse(roomSearch.fits(world, 1, 1, 1, FULL));
        assertArrayEquals(before, world.all());
    }

    /** Random caves: nothing gets lost, and something is only left over if there was really no room anywhere. */
    @Test
    void nothingIsLost() {
        Random random = new Random(7);
        int withoutRoom = 0;
        for (int attempt = 0; attempt < 3000; attempt++) {
            TestWorld world = new TestWorld(
                1 + random.nextInt(5),
                1 + random.nextInt(5),
                1 + random.nextInt(5),
                attempt);
            int walls = random.nextInt(80);
            int full = random.nextInt(100);
            for (int x = 0; x < world.width; x++) {
                for (int y = 0; y < world.height; y++) {
                    for (int z = 0; z < world.depth; z++) {
                        int level = random.nextInt(100) < full ? FULL : random.nextInt(9);
                        world.set(x, y, z, random.nextInt(100) < walls ? WALL : level);
                    }
                }
            }
            int x = random.nextInt(world.width);
            int y = random.nextInt(world.height);
            int z = random.nextInt(world.depth);
            int steps = 1 + random.nextInt(30);
            long before = world.sum();
            boolean mayRise = random.nextBoolean();
            boolean room = RoomSearch.hasRoom(world, x, y, z, mayRise);
            boolean fits = roomSearch.fits(world, x, y, z, steps);
            assertEquals(before, world.sum());
            int leftover = roomSearch.spread(world, x, y, z, steps, mayRise);
            assertTrue(!mayRise || fits == (leftover == 0));
            assertEquals(before + steps, world.sum() + leftover);
            assertTrue(leftover >= 0 && (!room || leftover < steps));
            for (int level : world.all()) {
                assertTrue(level >= WALL && level <= FULL);
            }
            if (leftover > 0) {
                withoutRoom++;
                assertFalse(RoomSearch.hasRoom(world, x, y, z, mayRise));
                assertEquals(leftover, roomSearch.spread(world, x, y, z, leftover, mayRise));
            }
        }
        assertTrue(withoutRoom > 300 && withoutRoom < 2700, "without room: " + withoutRoom);
    }
}
