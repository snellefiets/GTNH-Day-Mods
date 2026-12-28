package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Every block costs 100 microseconds here, so 18 fit into one tick. */
class FlowRoundTest {

    private static final int PER_BLOCK = 100_000;
    private static final int PER_TICK = 18;

    private static final int INTERVAL = 5;
    private static int interval = INTERVAL;
    private static final FlowingLiquid WATER = new FlowingLiquid(0, "water", null, null, () -> interval, true);

    private final Set<ChunkData> near = new HashSet<>();
    private final Set<ChunkData> resting = new HashSet<>();
    private final Map<ChunkData, List<Integer>> calculated = new HashMap<>();
    private long now;
    private final TickClock clock = new TickClock(() -> now, () -> 2000);
    private final FlowRound round = new FlowRound(WATER, this::calculate, near::contains, resting::contains);

    @BeforeAll
    static void onlyWater() {
        FlowingLiquids.set(WATER);
    }

    private void calculate(ChunkData data, int spot) {
        now += PER_BLOCK;
        calculated.computeIfAbsent(data, d -> new ArrayList<>())
            .add(spot);
    }

    private int count(ChunkData data) {
        return calculated.getOrDefault(data, new ArrayList<>())
            .size();
    }

    private ChunkData chunk(boolean isNear, int active) {
        ChunkData data = new ChunkData();
        if (isNear) {
            near.add(data);
        }
        for (int spot = 0; spot < active; spot++) {
            round.wake(data, spot);
        }
        return data;
    }

    private void tick(int far) {
        clock.begin();
        round.tick();
        round.calculateNear(clock);
        round.calculateFar(clock, far);
        clock.end();
    }

    @Test
    void nearOnesAllCalculateAtTheInterval() {
        ChunkData data = chunk(true, 10);
        for (int t = 1; t <= INTERVAL; t++) {
            assertEquals(0, count(data));
            tick(0);
        }
        assertEquals(10, count(data));
        assertEquals(0, data.activeCount());
    }

    /** A new interval applies from the next round on, without a restart. */
    @Test
    void intervalChangesInTheRunningGame() {
        ChunkData data = chunk(true, 1);
        try {
            interval = 4 * INTERVAL;
            for (int t = 1; t < 4 * INTERVAL; t++) {
                tick(0);
                assertEquals(0, count(data));
            }
            tick(0);
            assertEquals(1, count(data));
            interval = 1;
            round.wake(data, 0);
            tick(0);
            assertEquals(2, count(data));
        } finally {
            interval = INTERVAL;
        }
    }

    /** A big round takes several ticks, keeps the time and leaves nothing behind. */
    @Test
    void goesOnInTheNextTick() {
        ChunkData one = chunk(true, 40);
        ChunkData other = chunk(true, 40);
        for (int t = 1; t < INTERVAL; t++) {
            tick(0);
        }
        for (int t = 1; t <= 5; t++) {
            tick(0);
            assertEquals(Math.min(80, t * PER_TICK), count(one) + count(other));
        }
        assertEquals(40, new HashSet<>(calculated.get(one)).size());
        assertEquals(40, new HashSet<>(calculated.get(other)).size());
        assertTrue(clock.highest() <= 2);
    }

    /** Whoever is woken in the current round only gets a turn in the next one, even if the round takes long. */
    @Test
    void everyoneGetsOneTurnBeforeAnyoneGetsTwo() {
        ChunkData data = chunk(true, 60);
        for (int t = 0; t < 60; t++) {
            tick(0);
            int before = count(data);
            if (before > 0 && before < 60) {
                round.wake(
                    data,
                    calculated.get(data)
                        .get(0));
            }
        }
        List<Integer> all = calculated.get(data);
        assertEquals(60, new HashSet<>(all.subList(0, 60)).size());
        assertEquals(61, all.size());
    }

    /** As long as a chunk still has to be sealed, everyone there waits, even in the middle of a round. */
    @Test
    void restingChunkWaitsWithoutLosingAnything() {
        for (boolean isNear : new boolean[] { true, false }) {
            ChunkData sleeper = chunk(isNear, 40);
            ChunkData other = chunk(isNear, 10);
            while (count(sleeper) == 0) {
                tick(5);
            }
            int soFar = count(sleeper);
            assertTrue(soFar < 40);
            resting.add(sleeper);
            for (int t = 0; t < 10 * INTERVAL; t++) {
                tick(5);
            }
            assertEquals(soFar, count(sleeper));
            assertEquals(40 - soFar, sleeper.activeCount());
            assertEquals(10, count(other));
            resting.clear();
            for (int t = 0; t < 10 * INTERVAL; t++) {
                tick(5);
            }
            assertEquals(40, new HashSet<>(calculated.get(sleeper)).size());
            assertEquals(40, count(sleeper));
            assertEquals(0, sleeper.activeCount());
        }
    }

    @Test
    void farOnesShareTheQuota() {
        List<ChunkData> farOnes = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            farOnes.add(chunk(false, 7));
        }
        for (int t = 1; t < INTERVAL; t++) {
            tick(5);
        }
        for (int t = 1; t <= 14; t++) {
            tick(5);
            int sum = 0;
            for (ChunkData data : farOnes) {
                sum += count(data);
            }
            assertEquals(5 * t, sum);
        }
    }

    /** Even a few far blocks never flow faster than near ones. */
    @Test
    void farOnesKeepTheInterval() {
        ChunkData data = chunk(false, 1);
        for (int t = 0; t < 10 * INTERVAL; t++) {
            tick(64);
            round.wake(data, 0);
        }
        assertEquals(10, count(data));
    }

    /** If a player comes closer, nobody there waits for the slow round. */
    @Test
    void comingCloserFetchesFromTheFarRound() {
        ChunkData data = chunk(false, 50);
        for (int t = 0; t < INTERVAL + 3; t++) {
            tick(2);
        }
        assertEquals(8, count(data));
        near.add(data);
        for (int t = 0; t < INTERVAL + 3; t++) {
            tick(0);
        }
        assertEquals(50, count(data));
        assertEquals(50, new HashSet<>(calculated.get(data)).size());
    }

    /**
     * Unloaded in the middle of the round: Nobody calculates there anymore. After loading it goes on with what is still
     * missing.
     */
    @Test
    void unloadedAndLoadedAgain() {
        for (boolean isNear : new boolean[] { true, false }) {
            ChunkData data = chunk(isNear, 50);
            while (count(data) == 0) {
                tick(PER_TICK);
            }
            round.wake(data, 100);
            round.forget(data);
            for (int t = 0; t < 2 * INTERVAL; t++) {
                tick(PER_TICK);
            }
            assertEquals(PER_TICK, count(data));
            assertEquals(51 - PER_TICK, data.activeCount());
            round.add(data);
            for (int t = 0; t < 2 * INTERVAL; t++) {
                tick(PER_TICK);
            }
            assertEquals(51, count(data));
            assertEquals(51, new HashSet<>(calculated.get(data)).size());
        }
    }

    /**
     * If the liquid is standing still, the round is left as it is. After that it goes on exactly there, also for newly
     * woken ones.
     */
    @Test
    void switchedOffTheRoundStandsStill() {
        for (boolean isNear : new boolean[] { true, false }) {
            ChunkData data = chunk(isNear, 50);
            while (count(data) == 0) {
                tick(PER_TICK);
            }
            for (int t = 0; t < 1000; t++) {
                round.tick();
            }
            round.wake(data, 100);
            assertEquals(PER_TICK, count(data));
            assertEquals(51 - PER_TICK, data.activeCount());
            for (int t = 0; t < 2 * INTERVAL; t++) {
                tick(PER_TICK);
            }
            assertEquals(51, count(data));
            assertEquals(51, new HashSet<>(calculated.get(data)).size());
        }
    }

    /** Wake randomly, change time and nearness: In the end everyone is calculated as often as they were woken. */
    @Test
    void nothingIsLeftBehind() {
        Random random = new Random(4);
        List<ChunkData> chunks = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            chunks.add(chunk(i < 6, 0));
        }
        int woken = 0;
        for (int t = 0; t < 4000; t++) {
            if (t < 1000) {
                ChunkData data = chunks.get(random.nextInt(12));
                int before = data.activeCount();
                round.wake(data, random.nextInt(500));
                woken += data.activeCount() - before;
                ChunkData wanderer = chunks.get(random.nextInt(12));
                if (!near.remove(wanderer)) {
                    near.add(wanderer);
                }
            }
            tick(1);
        }
        int sum = 0;
        for (ChunkData data : chunks) {
            assertEquals(0, data.activeCount());
            sum += count(data);
        }
        assertEquals(woken, sum);
    }
}
