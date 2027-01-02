package com.snellefiets.daywaterflows.messenger;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static com.snellefiets.daywaterflows.flow.IRuleWorld.WALL;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.snellefiets.daywaterflows.config.ControlTickerConfig;
import com.snellefiets.daywaterflows.config.MessengerConfig;
import com.snellefiets.daywaterflows.flow.FlowRules;
import com.snellefiets.daywaterflows.flow.TestWorld;

class MessengersTest {

    private static final int TICKS_PER_MINUTE = 1200;
    private static final int TICKS_PER_ROUND = 5;

    private final FlowRules flowRules = new FlowRules(2, 4, 8);

    @BeforeEach
    void defaults() {
        ControlTickerConfig.minDifference = 2;
        MessengerConfig.enabled = true;
        MessengerConfig.strategy = Strategy.ZIGZAG;
        MessengerConfig.count = 4;
        MessengerConfig.distance = 10_000;
        MessengerConfig.rings = 6;
        MessengerConfig.interval = 200;
        MessengerConfig.intervalAfterFind = 20;
    }

    private void play(TestWorld world, Messengers messengers, int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            messengers.tick(() -> false);
            if (tick % TICKS_PER_ROUND == 0) {
                world.round(flowRules);
            }
        }
    }

    /** 200 blocks long, one step every 25 blocks, with walls that leave a gap on alternating sides. */
    private static TestWorld slope() {
        TestWorld lake = new TestWorld(200, 2, 20);
        for (int x = 0; x < 200; x++) {
            for (int z = 0; z < 20; z++) {
                boolean isGap = x % 80 < 40 ? z < 4 : z > 15;
                lake.set(x, 0, z, x % 40 == 20 && !isGap ? WALL : Math.min(FULL, 1 + x / 25));
            }
        }
        return lake;
    }

    private static int difference(TestWorld world) {
        int lowest = FULL;
        int highest = 0;
        for (int x = 0; x < world.width; x++) {
            for (int z = 0; z < world.depth; z++) {
                int level = world.level(x, 0, z);
                lowest = level == WALL ? lowest : Math.min(lowest, level);
                highest = Math.max(highest, level);
            }
        }
        return highest - lowest;
    }

    @ParameterizedTest
    @EnumSource(Strategy.class)
    void aLongSlopeEvensOut(Strategy strategy) {
        MessengerConfig.strategy = strategy;
        TestWorld lake = slope();
        long sum = lake.sum();
        play(lake, new Messengers(new TestStarts(lake), flowRules), 120 * TICKS_PER_MINUTE);
        assertEquals(1, difference(lake));
        assertEquals(sum, lake.sum());
    }

    @Test
    void doesNothingWhenSwitchedOff() {
        MessengerConfig.enabled = false;
        TestWorld lake = slope();
        int[] before = lake.all();
        Messengers messengers = new Messengers(new TestStarts(lake), flowRules);
        play(lake, messengers, 10 * TICKS_PER_MINUTE);
        assertArrayEquals(before, lake.all());
        assertEquals(0, messengers.sent());
        MessengerConfig.enabled = true;
        play(lake, messengers, TICKS_PER_MINUTE);
        assertTrue(messengers.found() > 0);
    }

    /** Everything at 7/8, so nobody finds anything. */
    @Test
    void theIntervalSetsThePace() {
        TestWorld lake = new TestWorld(30, 2, 30);
        lake.fill(0, 1, 7);
        Messengers rare = new Messengers(new TestStarts(lake), flowRules);
        play(lake, rare, 10 * TICKS_PER_MINUTE);
        assertEquals(4 * 59, rare.sent(), 4);
        MessengerConfig.interval = 20;
        Messengers often = new Messengers(new TestStarts(lake), flowRules);
        play(lake, often, 10 * TICKS_PER_MINUTE);
        assertEquals(4 * 599, often.sent(), 8);
    }

    @Test
    void comesFasterAsLongAsItFindsSomething() {
        MessengerConfig.rings = 0;
        TestWorld lake = new TestWorld(100, 2, 100);
        for (int x = 0; x < 100; x++) {
            for (int z = 0; z < 100; z++) {
                lake.set(x, 0, z, x < 50 ? 1 : FULL);
            }
        }
        Messengers messengers = new Messengers(new TestStarts(lake), flowRules);
        for (int tick = 0; tick < 200 + 10 * 20 + 10; tick++) {
            messengers.tick(() -> false);
        }
        assertEquals(4 * 11, messengers.found());
    }

    /** The clock stops them after every piece. They still get through, and nothing is lost. */
    @Test
    void goesOnWhereItWasInterrupted() {
        TestWorld lake = slope();
        long sum = lake.sum();
        Messengers messengers = new Messengers(new TestStarts(lake), flowRules);
        int[] asked = { 0 };
        for (int tick = 0; tick < 60 * TICKS_PER_MINUTE; tick++) {
            messengers.tick(() -> asked[0]++ % 2 == 1);
            assertEquals(sum, lake.sum());
        }
        assertTrue(messengers.found() > 0);
    }

    @Test
    void theHighestValuesEndToo() {
        MessengerConfig.count = 1000;
        MessengerConfig.distance = 100_000;
        MessengerConfig.rings = 100_000;
        MessengerConfig.interval = 1;
        MessengerConfig.intervalAfterFind = 1;
        TestWorld lake = slope();
        long sum = lake.sum();
        Messengers messengers = new Messengers(new TestStarts(lake), flowRules);
        int[] left = { 0 };
        for (int tick = 0; tick < 2000; tick++) {
            left[0] = 200;
            messengers.tick(() -> left[0]-- <= 0);
        }
        assertTrue(messengers.found() > 0);
        assertEquals(sum, lake.sum());
    }

    /** Walls, slopes, holes and levels at random. */
    @ParameterizedTest
    @EnumSource(Strategy.class)
    void nothingIsLostInRandomWorlds(Strategy strategy) {
        MessengerConfig.strategy = strategy;
        for (int seed = 0; seed < 10; seed++) {
            TestWorld world = new TestWorld(60, 3, 60, seed);
            for (int x = 0; x < 60; x++) {
                for (int z = 0; z < 60; z++) {
                    world.set(x, 0, z, world.random(4) == 0 ? WALL : FULL);
                    world.set(x, 1, z, world.random(4) == 0 ? WALL : world.random(9));
                }
            }
            long sum = world.sum();
            MessengerConfig.rings = seed * 4;
            play(world, new Messengers(new TestStarts(world), flowRules), 5 * TICKS_PER_MINUTE);
            assertEquals(sum, world.sum(), "seed " + seed);
        }
    }
}
