package com.snellefiets.daywaterflows.leveling;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static com.snellefiets.daywaterflows.flow.IRuleWorld.WALL;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.flow.FlowRules;
import com.snellefiets.daywaterflows.flow.TestWorld;

class LevelingRuleTest {

    private static final int RANGE = 32;
    private static final int ROUNDS_PER_MINUTE = 20 * 60 / 5;
    /** 4 per tick, a round has 5 ticks. */
    private static final int COLUMNS_PER_ROUND = 4 * 5;

    private final FlowRules flowRules = new FlowRules(2, 4, 8);
    private final LevelingRule levelingRule = new LevelingRule(flowRules, RANGE, 2);

    /**
     * 61 x 61 blocks, 3 deep. After every round a device at the shore takes what is in its block at
     * the bottom. After at most 45 minutes half of it is out, after at most 3 hours it is 85 %.
     */
    @Test
    void aLakeRunsAlmostEmpty() {
        TestWorld lake = new TestWorld(61, 4, 61, 7);
        lake.fill(0, 3, FULL);
        long start = lake.sum();
        long drained = 0;
        int half = 0;
        int round = 0;
        int column = 0;
        while (drained * 100 < start * 85 && round < 180 * ROUNDS_PER_MINUTE) {
            round++;
            drained += lake.takeAll(flowRules, 0, 0, 30);
            lake.round(flowRules);
            for (int i = 0; i < COLUMNS_PER_ROUND; i++) {
                column(lake, column % 61, column / 61);
                column = (column + 1) % (61 * 61);
            }
            assertEquals(start, lake.sum() + drained);
            if (half == 0 && drained * 2 >= start) {
                half = round;
            }
        }
        String when = half / ROUNDS_PER_MINUTE + " and " + round / ROUNDS_PER_MINUTE + " minutes";
        assertTrue(half > 0 && half <= 45 * ROUNDS_PER_MINUTE, when);
        assertTrue(drained * 100 >= start * 85, when);
    }

    /** Just like the control ticker: wake what can flow, and level out with the topmost block. */
    private void column(TestWorld world, int x, int z) {
        boolean isTop = true;
        for (int y = world.height - 1; y >= 0; y--) {
            if (world.level(x, y, z) <= 0) {
                continue;
            }
            if (flowRules.isStuck(world, x, y, z)) {
                world.wake(x, y, z);
            }
            if (isTop) {
                levelingRule.levelOut(world, x, y, z);
                isTop = false;
            }
        }
    }

    /** Level, or with differences of only 1 step. */
    @Test
    void aLevelLakeStaysAsItIs() {
        for (int level = 1; level <= FULL; level++) {
            TestWorld lake = new TestWorld(40, 3, 40, level);
            for (int x = 0; x < lake.width; x++) {
                for (int z = 0; z < lake.depth; z++) {
                    lake.set(x, 0, z, FULL);
                    lake.set(x, 1, z, level > 1 && lake.random(3) == 0 ? level - 1 : level);
                }
            }
            int[] before = lake.all();
            for (int i = 0; i < 50_000; i++) {
                column(lake, lake.random(40), lake.random(40));
            }
            lake.untilCalm(flowRules, 100);
            assertArrayEquals(before, lake.all(), "level " + level);
        }
    }

    /** Exactly 32 blocks far, not further. */
    @Test
    void reachesUpToTheRange() {
        assertEquals(FULL - 1, attempt(channel(RANGE + 1), 6).actual(0, 0, 0));
        assertEquals(FULL, attempt(channel(RANGE + 2), 6).actual(0, 0, 0));
    }

    @Test
    void theFirstLowerOneGetsAStep() {
        TestWorld channel = channel(10);
        channel.set(5, 0, 0, 3);
        attempt(channel, 6);
        assertEquals(FULL - 1, channel.actual(0, 0, 0));
        assertEquals(4, channel.actual(5, 0, 0));
        assertEquals(6, channel.actual(9, 0, 0));
    }

    @Test
    void itEndsAtTheseSpots() {
        for (int testCase = 0; testCase < 4; testCase++) {
            TestWorld channel = channel(10);
            if (testCase == 0) {
                channel.set(5, 0, 0, WALL);
            } else if (testCase == 1) {
                channel.set(5, 0, 0, 0);
            } else if (testCase == 2) {
                // Here is water above it, that is not a surface
                channel.set(5, 1, 0, 1);
            } else {
                // From here it first goes uphill, the valley behind it cannot be seen
                channel.set(0, 0, 0, 7);
                channel.set(9, 0, 0, 5);
            }
            int[] before = channel.all();
            attempt(channel, 6);
            assertArrayEquals(before, channel.all(), "case " + testCase);
        }
    }

    /** It only gets around the corner in a zigzag. */
    @Test
    void worksInZigzagToo() {
        TestWorld world = new TestWorld(12, 1, 12);
        world.fill(0, 1, WALL);
        int x = 0;
        int z = 0;
        for (int i = 0; i < 20; i++) {
            world.set(x, 0, z, FULL);
            x += i % 2 == 0 ? 1 : 0;
            z += i % 2 == 0 ? 0 : 1;
        }
        world.set(9, 0, 9, 2);
        attempt(world, 200);
        assertEquals(FULL - 1, world.actual(0, 0, 0));
        assertEquals(3, world.actual(9, 0, 9));
    }

    /** A block with only 1 or 2 steps cannot give anything to anyone. */
    @Test
    void littleBecomesNothing() {
        for (int level = 1; level <= 2; level++) {
            TestWorld world = new TestWorld(5, 1, 1);
            world.fill(0, 1, 1);
            world.set(0, 0, 0, level);
            assertFalse(levelingRule.levelOut(world, 0, 0, 0));
        }
    }

    /** Full except for the last block, which is at 6. Both ends are closed. */
    private static TestWorld channel(int length) {
        TestWorld channel = new TestWorld(length, 2, 1);
        channel.fill(0, 1, FULL);
        channel.set(length - 1, 0, 0, 6);
        return channel;
    }

    /** Asks until a step has moved from the first block. With 4 directions 200 attempts are always enough for that. */
    private TestWorld attempt(TestWorld world, int min) {
        for (int i = 0; i < Math.max(200, min) && !levelingRule.levelOut(world, 0, 0, 0); i++) {}
        return world;
    }
}
