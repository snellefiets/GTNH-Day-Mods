package com.snellefiets.daywaterflows.flow;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static com.snellefiets.daywaterflows.flow.IRuleWorld.WALL;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Random;

import org.junit.jupiter.api.Test;

/** Every test compares the sum of the steps before and after. */
class FlowRulesTest {

    private static final int ENOUGH = 50_000;

    private final FlowRules rules = new FlowRules(2, 4, 8);

    /** A bucket on a large area becomes a flat puddle. */
    @Test
    void aBucketBecomesAFlatPuddle() {
        TestWorld world = new TestWorld(41, 4, 41);
        world.set(20, 0, 20, FULL);
        calm(world, 20, 0, 20);
        int blocks = 0;
        for (int level : world.all()) {
            assertTrue(level <= 2, "nowhere more than 2 steps");
            blocks += level > 0 ? 1 : 0;
        }
        assertTrue(blocks >= 4, "at least 4 blocks wet, there are " + blocks);
    }

    /** The last step runs to the edge from up to 4 blocks away, at 5 it stays lying. */
    @Test
    void theLastStepFindsTheEdge() {
        for (int distance = 1; distance <= 8; distance++) {
            TestWorld world = new TestWorld(16, 4, 1);
            for (int x = 0; x < 2 + distance; x++) {
                world.set(x, 0, 0, WALL);
                world.set(x, 1, 0, WALL);
            }
            world.set(0, 2, 0, WALL);
            world.set(1, 2, 0, WALL);
            world.set(2, 2, 0, 1);
            calm(world, 2, 2, 0);
            assertEquals(distance > 4 ? 1 : 0, world.level(2, 2, 0), "edge in " + distance + " blocks");
        }
    }

    /** Another liquid was like a wall here and is gone now: The last step hears of it. */
    @Test
    void whenAWallGoesTheLastStepFindsTheEdge() {
        for (int distance = 1; distance <= 5; distance++) {
            for (int height = 0; height <= 1; height++) {
                TestWorld world = new TestWorld(8, 3, 1);
                for (int x = 0; x < 8; x++) {
                    world.set(x, 0, 0, WALL);
                }
                world.set(1, 1, 0, 1);
                world.set(0, 1, 0, WALL);
                // Above, it blocks the way to the edge, below, it is the ground itself
                world.set(1 + distance, height, 0, WALL);
                world.set(2 + distance, 1, 0, WALL);
                if (height == 1) {
                    world.set(1 + distance, 0, 0, 0);
                }
                calm(world, 1, 1, 0);
                int at = 1;
                while (world.level(at, 1, 0) != 1) {
                    at++;
                }
                world.set(1 + distance, height, 0, 0);
                rules.wallGone(world, 1 + distance, height, 0);
                world.untilCalm(rules, 1000);
                assertEquals(
                    1 + distance - at > 4 ? 0 : 1,
                    world.level(1 + distance, 0, 0),
                    distance + " far, height " + height);
                assertEquals(1, world.sum());
            }
        }
    }

    /** A wall between puddle and edge, and the water stays lying. */
    @Test
    void thereIsNoEdgeBehindAWall() {
        TestWorld world = new TestWorld(8, 4, 1);
        for (int x = 0; x < 4; x++) {
            world.set(x, 0, 0, WALL);
        }
        world.set(2, 1, 0, WALL);
        world.set(0, 1, 0, 1);
        calm(world, 0, 1, 0);
        assertEquals(1, world.level(0, 1, 0) + world.level(1, 1, 0));
    }

    /**
     * A bucket runs through a tunnel out of the rock. From the very back it is at most 4 blocks to the
     * edge, so in the end no film is left hanging in it either.
     */
    @Test
    void everythingRunsOutOfTheRock() {
        for (int tunnel = 0; tunnel <= 3; tunnel++) {
            for (int attempt = 0; attempt < 50; attempt++) {
                TestWorld world = new TestWorld(16, 9, 5, attempt);
                for (int x = 0; x <= tunnel; x++) {
                    for (int z = 0; z < 5; z++) {
                        for (int y = 0; y < 9; y++) {
                            world.set(x, y, z, z == 2 && y == 6 ? 0 : WALL);
                        }
                    }
                }
                world.set(0, 6, 2, FULL);
                calm(world, 0, 6, 2);
                for (int x = 0; x <= tunnel; x++) {
                    assertEquals(0, world.level(x, 6, 2), "tunnel " + tunnel + ", block " + x);
                }
            }
        }
    }

    /** The lake below a ledge sinks. Only then does the last step on it have an edge. */
    @Test
    void whenTheLakeSinksTheLedgeRunsDry() {
        TestWorld world = new TestWorld(8, 2, 1);
        for (int x = 0; x < 8; x++) {
            world.set(x, 0, 0, x < 4 ? WALL : FULL);
        }
        world.set(1, 1, 0, 1);
        calm(world, 1, 1, 0);
        assertEquals(1, world.level(1, 1, 0), "there is no edge above full water");
        world.set(4, 0, 0, 7);
        rules.levelDropped(world, 4, 0, 0, FULL);
        calm(world);
        assertEquals(0, world.level(1, 1, 0));
        assertEquals(FULL, world.level(4, 0, 0));
    }

    /** Hole in the bottom of a lake. Afterwards exactly what is missing above stands below. */
    @Test
    void aLakeDrainsThroughAHole() {
        TestWorld world = new TestWorld(21, 14, 21);
        world.fill(8, 9, WALL);
        world.fill(9, 12, FULL);
        world.set(10, 8, 10, 0);
        calm(world, 10, 9, 10);
        long below = 0;
        for (int x = 0; x < 21; x++) {
            for (int z = 0; z < 21; z++) {
                for (int y = 0; y < 8; y++) {
                    below += world.level(x, y, z);
                }
            }
        }
        assertTrue(below > 21 * 21 * FULL, "more than a third of the lake is below, there are " + below + " steps");
    }

    /** Water falls through a shaft and collects at the bottom, nothing stays stuck. */
    @Test
    void inAShaftEverythingFallsDown() {
        TestWorld world = new TestWorld(1, 20, 1);
        for (int y = 5; y < 20; y += 3) {
            world.set(0, y, 0, 5);
        }
        world.wakeAll();
        calm(world);
        assertEquals(FULL, world.level(0, 0, 0));
        assertEquals(FULL, world.level(0, 1, 0));
        assertEquals(FULL, world.level(0, 2, 0));
        assertEquals(1, world.level(0, 3, 0));
        assertEquals(0, world.level(0, 4, 0));
    }

    /** A level body of water has nothing to do, even if someone wakes it. */
    @Test
    void levelWaterStaysPut() {
        for (int level = 1; level <= FULL; level++) {
            TestWorld world = new TestWorld(12, 3, 12);
            world.fill(0, 1, FULL);
            world.fill(1, 2, level);
            int[] before = world.all();
            world.wakeAll();
            assertEquals(1, world.untilCalm(rules, ENOUGH), "one round, then it is calm");
            assertArrayEquals(before, world.all());
        }
    }

    /** A difference of one step is not enough, otherwise it would slosh back and forth forever. */
    @Test
    void aDifferenceOfOneStepStays() {
        TestWorld world = new TestWorld(2, 1, 1);
        world.set(0, 0, 0, 5);
        world.set(1, 0, 0, 4);
        calm(world, 0, 0, 0);
        assertArrayEquals(new int[] { 5, 4 }, world.all());
    }

    /** 300 random caves: Nothing is lost, and everything comes to rest. */
    @Test
    void nothingIsLostInRandomCaves() {
        Random random = new Random(7);
        for (int cave = 0; cave < 300; cave++) {
            TestWorld world = new TestWorld(16, 10, 16, cave);
            fillRandomly(world, random, 35, 25);
            world.wakeAll();
            calm(world);
        }
    }

    /**
     * At the border of the loaded world everything waits. If the neighbor is added, it is
     * enough to look at the border as deep as the last step searches.
     */
    @Test
    void atTheEdgeItWaitsUntilTheNeighborIsLoaded() {
        Random random = new Random(11);
        for (int attempt = 0; attempt < 200; attempt++) {
            TestWorld world = new TestWorld(24, 8, 8, attempt);
            fillRandomly(world, random, 15, 20);
            world.lock(12, 24, 0, 8, true);
            world.wakeAll();
            calm(world);
            world.lock(12, 24, 0, 8, false);
            for (int x = 12 - 4; x < 12 + 4; x++) {
                for (int y = 0; y < 8; y++) {
                    for (int z = 0; z < 8; z++) {
                        if (rules.canFlow(world, x, y, z)) {
                            world.wake(x, y, z);
                        }
                    }
                }
            }
            long before = world.sum();
            world.untilCalm(rules, ENOUGH);
            assertEquals(before, world.sum());
            // The other half was never awake. Only what hangs at the border is checked
            for (int y = 0; y < 8; y++) {
                for (int z = 0; z < 8; z++) {
                    for (int x = 8; x < 16; x++) {
                        assertFalse(rules.canFlow(world, x, y, z), "forgotten: " + x + ", " + y + ", " + z);
                    }
                }
            }
        }
    }

    /** A block full of water without a wall in front of it. The hardest case for the number of active blocks. */
    @Test
    void aDamBreachLosesNothing() {
        TestWorld world = new TestWorld(60, 14, 20);
        for (int x = 0; x < 30; x++) {
            for (int y = 0; y < 12; y++) {
                for (int z = 0; z < 20; z++) {
                    world.set(x, y, z, FULL);
                }
            }
        }
        world.wakeAll();
        calm(world);
    }

    /** 5 steps, then all 4s, 3 at the end. Up to 8 blocks far this levels out. */
    @Test
    void aFlatSlopeFindsItsDip() {
        for (int distance = 2; distance <= 12; distance++) {
            TestWorld world = slope(distance);
            assertFalse(rules.canFlow(world, 0, 0, 0));
            assertEquals(distance <= 8, rules.findsDip(world, 0, 0, 0), "dip in " + distance + " blocks");
            world.wake(0, 0, 0);
            calm(world);
            assertEquals(distance <= 8 ? 4 : 5, world.level(0, 0, 0), "dip in " + distance + " blocks");
            assertEquals(distance <= 8 ? 4 : 3, world.level(distance, 0, 0), "dip in " + distance + " blocks");
        }
    }

    /** An empty block is a dip too. Only one step gets there, the flowing does the rest. */
    @Test
    void anEmptyBlockIsADipToo() {
        TestWorld world = new TestWorld(4, 1, 1);
        world.set(0, 0, 0, 2);
        world.set(1, 0, 0, 1);
        assertFalse(rules.canFlow(world, 0, 0, 0));
        world.wake(0, 0, 0);
        calm(world);
        assertArrayEquals(new int[] { 1, 1, 1, 0 }, world.all());
    }

    @Test
    void theSearchEndsAtTheseSpots() {
        for (int scenario = 0; scenario < 4; scenario++) {
            TestWorld world = slope(5);
            if (scenario == 0) {
                world.set(2, 0, 0, WALL);
            } else if (scenario == 1) {
                // In between it stands higher
                world.set(2, 0, 0, 6);
            } else if (scenario == 2) {
                // There is still liquid above, that is not a surface
                world.set(2, 1, 0, 1);
            } else {
                // And above the block itself
                world.set(0, 1, 0, 1);
            }
            assertFalse(rules.findsDip(world, 0, 0, 0), "case " + scenario);
        }
    }

    /**
     * The nearer one always gets something, exactly one step. At the same distance every side gets a turn once.
     */
    @Test
    void theNearestDipWins() {
        boolean[] hadTurn = new boolean[Sides.COUNT];
        for (int attempt = 0; attempt < 200; attempt++) {
            TestWorld world = new TestWorld(17, 1, 17, attempt);
            world.fill(0, 1, FULL - 1);
            world.set(8, 0, 8, FULL);
            int near = attempt % Sides.COUNT;
            for (int side = 0; side < Sides.COUNT; side++) {
                int distance = side == near ? 4 : 5;
                world.set(8 + Sides.DX[side] * distance, 0, 8 + Sides.DZ[side] * distance, 1);
            }
            rules.calculate(world, 8, 0, 8);
            assertEquals(2, world.level(8 + Sides.DX[near] * 4, 0, 8 + Sides.DZ[near] * 4));

            world.fill(0, 1, FULL - 1);
            world.set(8, 0, 8, FULL);
            for (int side = 0; side < Sides.COUNT; side++) {
                world.set(8 + Sides.DX[side] * 3, 0, 8 + Sides.DZ[side] * 3, 1);
            }
            rules.calculate(world, 8, 0, 8);
            for (int side = 0; side < Sides.COUNT; side++) {
                hadTurn[side] |= world.level(8 + Sides.DX[side] * 3, 0, 8 + Sides.DZ[side] * 3) == 2;
            }
        }
        assertArrayEquals(new boolean[] { true, true, true, true }, hadTurn);
    }

    /** 0 switches it off. */
    @Test
    void withoutADipTheSlopeStays() {
        FlowRules without = new FlowRules(2, 4, 0);
        TestWorld world = slope(2);
        int[] before = world.all();
        assertFalse(without.findsDip(world, 0, 0, 0));
        without.calculate(world, 0, 0, 0);
        assertArrayEquals(before, world.all());
    }

    /** Together the two questions say exactly whether a block moves when it gets its turn. */
    @Test
    void theQuestionsTellTheTruth() {
        Random random = new Random(5);
        for (int cave = 0; cave < 20; cave++) {
            TestWorld world = new TestWorld(14, 6, 14, cave);
            fillRandomly(world, random, 15, 40);
            for (int pass = 0; pass < 3; pass++) {
                for (int y = 0; y < world.height; y++) {
                    for (int z = 0; z < world.depth; z++) {
                        for (int x = 0; x < world.width; x++) {
                            boolean said = rules.canFlow(world, x, y, z) || rules.findsDip(world, x, y, z);
                            int[] before = world.all();
                            rules.calculate(world, x, y, z);
                            assertEquals(said, !Arrays.equals(before, world.all()), x + ", " + y + ", " + z);
                        }
                    }
                }
            }
        }
    }

    /** A channel: 5 steps at the front, 3 at this distance, 4 in between. */
    private static TestWorld slope(int distance) {
        TestWorld world = new TestWorld(distance + 1, 2, 1);
        world.fill(0, 1, 4);
        world.set(0, 0, 0, 5);
        world.set(distance, 0, 0, 3);
        return world;
    }

    private static void fillRandomly(TestWorld world, Random random, int percentWall, int percentWater) {
        for (int x = 0; x < world.width; x++) {
            for (int y = 0; y < world.height; y++) {
                for (int z = 0; z < world.depth; z++) {
                    int roll = random.nextInt(100) - percentWall;
                    world.set(x, y, z, roll < 0 ? WALL : roll < percentWater ? 1 + random.nextInt(FULL) : 0);
                }
            }
        }
    }

    private void calm(TestWorld world, int x, int y, int z) {
        FlowRules.wakeAround(world, x, y, z);
        calm(world);
    }

    private void calm(TestWorld world) {
        long before = world.sum();
        world.untilCalm(rules, ENOUGH);
        assertTrue(world.isCalm(), "it comes to rest");
        assertEquals(before, world.sum(), "no step lost, none added");
        assertEquals(0, world.couldFlow(rules), "nobody was forgotten while waking");
    }
}
