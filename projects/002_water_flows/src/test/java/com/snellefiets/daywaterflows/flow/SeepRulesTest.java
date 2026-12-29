package com.snellefiets.daywaterflows.flow;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static com.snellefiets.daywaterflows.flow.IRuleWorld.WALL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

/** Basins with a block with gaps in the wall. Whatever is missing inside has to be outside. */
class SeepRulesTest {

    private static final int ENOUGH = 100_000;
    private static final int TICKS_PER_STEP = 20;
    private static final int ROUNDS_PER_MINUTE = 1200 / TestWorld.TICKS_PER_ROUND;
    private static final int WALL_X = 10;
    private static final int Z = 5;
    private static final int EAST = 1;

    private final FlowRules rules = new FlowRules(2, 4, 8);
    private SeepRules seepage;

    private TestWorld seeping(TestWorld world) {
        seepage = new SeepRules(rules, 2, 8, () -> TICKS_PER_STEP);
        world.seepWith(seepage);
        return world;
    }

    /**
     * On the left a basin 3 deep, on the right a hall with its floor just as high and a deep shaft in it, in between a
     * wall.
     */
    private TestWorld basin(int thickness) {
        TestWorld world = seeping(new TestWorld(30, 12, 11));
        world.fill(0, 9, WALL);
        for (int z = 1; z < 10; z++) {
            for (int y = 6; y < 9; y++) {
                for (int x = 1; x < WALL_X; x++) {
                    world.set(x, y, z, FULL);
                }
                for (int x = WALL_X + thickness; x < 29; x++) {
                    world.set(x, y, z, 0);
                }
            }
            for (int y = 1; y < 6; y++) {
                for (int x = WALL_X + thickness; x < 29; x++) {
                    world.set(x, y, z, 0);
                }
            }
        }
        return world;
    }

    private static long outside(TestWorld world) {
        long sum = 0;
        for (int y = 0; y < world.height; y++) {
            for (int z = 0; z < world.depth; z++) {
                for (int x = WALL_X; x < world.width; x++) {
                    sum += Math.max(0, world.level(x, y, z));
                }
            }
        }
        return sum;
    }

    private long afterOneMinute(TestWorld world) {
        long before = world.sum();
        world.wakeAll();
        world.untilCalm(rules, ROUNDS_PER_MINUTE);
        assertEquals(before, world.sum(), "amount");
        return outside(world);
    }

    @Test
    void aPipeInTheWallLetsOneStepThroughPerSecond() {
        TestWorld world = basin(1);
        world.setLeaky(WALL_X, 6, Z);
        assertEquals(60, afterOneMinute(world), 2);
    }

    @Test
    void anOpenHoleIsMuchFaster() {
        TestWorld world = basin(1);
        world.set(WALL_X, 6, Z, 0);
        assertTrue(afterOneMinute(world) > 4 * 60);
    }

    /** One fence post with water on three sides still lets only one step through. */
    @Test
    void theSpeedBelongsToTheBlockWithGaps() {
        TestWorld world = basin(1);
        world.set(WALL_X, 6, Z, 0);
        world.setLeaky(WALL_X - 1, 6, Z);
        assertEquals(60, afterOneMinute(world), 2);
    }

    @Test
    void itAlsoDripsThroughTheFloor() {
        TestWorld world = basin(1);
        for (int y = 1; y < 5; y++) {
            world.set(4, y, Z, 0);
        }
        world.setLeaky(4, 5, Z);
        long before = world.sum();
        world.wakeAll();
        world.untilCalm(rules, ROUNDS_PER_MINUTE);
        assertEquals(before, world.sum());
        assertEquals(FULL, world.level(4, 1, Z));
    }

    /** Through a thick wall as well, but not any distance. */
    @Test
    void aWallCanBeTooThick() {
        for (int thickness = 1; thickness <= 9; thickness++) {
            TestWorld world = basin(thickness);
            for (int x = 0; x < thickness; x++) {
                world.setLeaky(WALL_X + x, 6, Z);
            }
            assertEquals(thickness <= 8, afterOneMinute(world) > 0, "thickness " + thickness);
        }
    }

    @Test
    void aCoverOnTheWetSideHoldsTight() {
        TestWorld world = basin(1);
        world.setLeaky(WALL_X, 6, Z);
        world.cover(WALL_X, 6, Z, Sides.opposite(EAST));
        assertEquals(0, afterOneMinute(world));
        assertTrue(world.isCalm());
    }

    /** A fence across a canal: in the end it is equally high on both sides, and then nobody calculates anymore. */
    @Test
    void aCanalWithAFenceLevelsOut() {
        TestWorld world = seeping(new TestWorld(21, 4, 3));
        world.fill(0, 4, WALL);
        for (int x = 1; x < 20; x++) {
            world.set(x, 1, 1, x < 10 ? FULL : 0);
        }
        world.setLeaky(10, 1, 1);
        long before = world.sum();
        world.wakeAll();
        assertTrue(world.untilCalm(rules, ENOUGH) < ENOUGH);
        assertEquals(before, world.sum());
        assertTrue(Math.abs(world.level(9, 1, 1) - world.level(11, 1, 1)) <= 1);
        assertTrue(world.level(11, 1, 1) >= 3);
    }

    /** A lake at rest with a fence in the middle costs nothing. */
    @Test
    void equalLevelsRest() {
        TestWorld world = seeping(new TestWorld(9, 4, 9));
        world.fill(0, 1, WALL);
        world.fill(1, 3, FULL);
        world.setLeaky(4, 1, 4);
        world.setLeaky(4, 2, 4);
        world.wakeAll();
        assertEquals(1, world.untilCalm(rules, ENOUGH));
    }

    /** Any caves full of pipes: The amount stays, and it always comes to rest. */
    @Test
    void nothingGetsLostAndItAlwaysEnds() {
        for (int seed = 0; seed < 40; seed++) {
            Random random = new Random(seed);
            TestWorld world = seeping(new TestWorld(14, 10, 14, seed));
            for (int y = 0; y < world.height; y++) {
                for (int z = 0; z < world.depth; z++) {
                    for (int x = 0; x < world.width; x++) {
                        int roll = random.nextInt(100);
                        if (roll < 25) {
                            world.setLeaky(x, y, z);
                        } else {
                            world.set(x, y, z, roll < 55 ? WALL : roll < 80 ? random.nextInt(FULL + 1) : 0);
                        }
                    }
                }
            }
            long before = world.sum();
            world.wakeAll();
            assertTrue(world.untilCalm(rules, ENOUGH) < ENOUGH, "never ends in world " + seed);
            assertEquals(before, world.sum(), "world " + seed);
        }
    }

    @Test
    void whoCouldSeepIsFound() {
        TestWorld world = basin(1);
        assertFalse(seepage.canSeep(world, WALL_X - 1, 6, Z));
        world.setLeaky(WALL_X, 6, Z);
        assertTrue(seepage.canSeep(world, WALL_X - 1, 6, Z));
        assertFalse(seepage.canSeep(world, WALL_X - 1, 7, Z));
        assertFalse(seepage.canSeep(world, WALL_X + 1, 6, Z));
    }
}
