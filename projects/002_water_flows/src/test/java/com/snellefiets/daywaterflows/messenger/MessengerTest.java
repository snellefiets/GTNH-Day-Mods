package com.snellefiets.daywaterflows.messenger;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static com.snellefiets.daywaterflows.flow.IRuleWorld.WALL;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import com.snellefiets.daywaterflows.flow.FlowRules;
import com.snellefiets.daywaterflows.flow.Surface;
import com.snellefiets.daywaterflows.flow.TestWorld;

class MessengerTest {

    private static final int FAR = 10_000;
    private final GivingRule rule = new GivingRule(new FlowRules(2, 4, 8), 2);

    /** Always sets off from the same block. */
    private int sendFrom(TestWorld world, int x, int z, Orders orders) {
        IStarts starts = new IStarts() {

            @Override
            public void refresh() {}

            @Override
            public Start pick() {
                return new Start(world, x, 0, z);
            }
        };
        return run(new Messenger(starts, orders, 1));
    }

    private static int run(Messenger messenger) {
        int pieces = 0;
        while (messenger.goOn()) {
            pieces++;
            assertTrue(pieces < 1_000_000, "it never comes back");
        }
        return messenger.moved();
    }

    /** Left half at 4/8, right half full. */
    @ParameterizedTest
    @CsvSource({ "0, 1", "1, 9", "2, 25", "6, 169" })
    void everyRingBringsMore(int rings, int steps) {
        TestWorld lake = new TestWorld(120, 2, 60);
        for (int x = 0; x < 120; x++) {
            for (int z = 0; z < 60; z++) {
                lake.set(x, 0, z, x < 60 ? 4 : FULL);
            }
        }
        // So that the find lies far enough inside, everything on the way there is just as low
        for (int x = 60; x < 80; x++) {
            lake.set(x, 0, 30, 4);
        }
        lake.set(80, 0, 30, FULL);
        Surface surface = new Surface(lake, 0);
        RingSharing sharing = new RingSharing(
            surface,
            rule,
            new RingWalk(surface, 30, 30, rings),
            new RingWalk(surface, 100, 30, rings));
        long before = lake.sum();
        while (sharing.goOn()) {}
        assertEquals(steps, sharing.moved());
        assertEquals(before, lake.sum());
        assertEquals(5, lake.level(30 + rings, 0, 30 - rings));
        assertEquals(4, lake.level(30 + rings + 1, 0, 30));
        assertEquals(7, lake.level(100 + rings, 0, 30 - rings));
        assertEquals(FULL, lake.level(100 + rings + 1, 0, 30));
    }

    @ParameterizedTest
    @EnumSource(Strategy.class)
    void goesNoFartherThanTheDistance(Strategy strategy) {
        TestWorld ditch = new TestWorld(101, 2, 1);
        ditch.fill(0, 1, 4);
        ditch.set(100, 0, 0, FULL);
        assertEquals(0, sendUntilFound(ditch, new Orders(strategy, 99, 0, rule)));
        assertEquals(1, sendUntilFound(ditch, new Orders(strategy, 100, 0, rule)));
    }

    /** The direction is random, so it needs a few tries. */
    private int sendUntilFound(TestWorld world, Orders orders) {
        for (int i = 0; i < 50; i++) {
            int moved = sendFrom(world, 0, 0, orders);
            if (moved > 0) {
                return moved;
            }
        }
        return 0;
    }

    @ParameterizedTest
    @EnumSource(Strategy.class)
    void aWallKeepsTwoLakesApart(Strategy strategy) {
        TestWorld world = new TestWorld(41, 2, 20);
        for (int x = 0; x < 41; x++) {
            for (int z = 0; z < 20; z++) {
                world.set(x, 0, z, x < 20 ? 4 : x == 20 ? WALL : FULL);
            }
        }
        int[] before = world.all();
        Orders orders = new Orders(strategy, FAR, 6, rule);
        for (int i = 0; i < 50; i++) {
            assertEquals(0, sendFrom(world, world.random(20), world.random(20), orders));
        }
        assertArrayEquals(before, world.all());
        world.set(20, 0, 10, 4);
        assertTrue(sendUntilFound(world, orders) > 0);
    }

    /** With differences of only 1 step nothing changes, no matter how many rings share. */
    @ParameterizedTest
    @EnumSource(Strategy.class)
    void aLevelLakeStaysAsItIs(Strategy strategy) {
        TestWorld lake = new TestWorld(40, 2, 40);
        for (int x = 0; x < 40; x++) {
            for (int z = 0; z < 40; z++) {
                lake.set(x, 0, z, FULL - lake.random(2));
            }
        }
        int[] before = lake.all();
        TestStarts starts = new TestStarts(lake);
        for (int i = 0; i < 200; i++) {
            assertEquals(0, run(new Messenger(starts, new Orders(strategy, FAR, 40, rule), 1)));
        }
        assertArrayEquals(before, lake.all());
    }

    @Test
    void comesBackIfEverythingIsFull() {
        TestWorld sea = new TestWorld(20, 2, 20);
        sea.fill(0, 1, FULL);
        Messenger messenger = new Messenger(new TestStarts(sea), new Orders(Strategy.ZIGZAG, FAR, 6, rule), 64);
        assertEquals(0, run(messenger));
        assertTrue(!messenger.hasStart());
    }

    /** While it is away, the water at its start has risen. So there is nothing to bring anymore. */
    @Test
    void looksAgainBeforeSharing() {
        TestWorld ditch = new TestWorld(60, 2, 1);
        ditch.fill(0, 1, 4);
        ditch.set(59, 0, 0, FULL);
        IStarts starts = new IStarts() {

            @Override
            public void refresh() {}

            @Override
            public Start pick() {
                return new Start(ditch, 0, 0, 0);
            }
        };
        for (int i = 0; i < 50; i++) {
            Messenger messenger = new Messenger(starts, new Orders(Strategy.ZIGZAG, FAR, 0, rule), 1);
            while (messenger.goOn() && !messenger.isSharing()) {}
            if (messenger.isSharing()) {
                ditch.set(0, 0, 0, 7);
                assertEquals(0, run(messenger));
                return;
            }
        }
        throw new AssertionError("it never found the full block");
    }
}
