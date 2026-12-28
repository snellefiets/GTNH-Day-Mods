package com.snellefiets.daywaterflows.leveling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.flow.ChunkData;

class ColumnRunnerTest {

    private static final int COLUMNS = 256;
    /** Default: 4 wet columns per tick. */
    private static final int EFFORT = 4 * ColumnRunner.WET;

    private final Set<ChunkData> chunks = new LinkedHashSet<>();
    /** When each column last had its turn, counted in visits. */
    private final Map<ChunkData, int[]> lastVisit = new IdentityHashMap<>();
    private final Map<ChunkData, boolean[]> wet = new IdentityHashMap<>();
    private int visits;
    /** After this many columns the time is up. */
    private int deadline = Integer.MAX_VALUE;
    private final ColumnRunner runner = ColumnRunner.forWet(this::check, () -> visits >= deadline);

    private boolean check(ChunkData data, int x, int z) {
        lastVisit.get(data)[z * 16 + x] = ++visits;
        return wet.get(data)[z * 16 + x];
    }

    private ChunkData chunk(boolean allWet) {
        ChunkData data = new ChunkData();
        lastVisit.put(data, new int[COLUMNS]);
        wet.put(data, new boolean[COLUMNS]);
        Arrays.fill(wet.get(data), allWet);
        return data;
    }

    private int run(int effort) {
        return runner.run(chunks, chunks::contains, effort);
    }

    /** After one pass every column had its turn exactly once, and that repeats in the same order. */
    @Test
    void everyColumnOncePerPass() {
        for (int i = 0; i < 25; i++) {
            chunks.add(chunk(true));
        }
        for (int pass = 1; pass <= 3; pass++) {
            for (int tick = 0; tick < 25 * COLUMNS / 4; tick++) {
                assertEquals(0, run(EFFORT));
            }
            assertEquals(pass * 25 * COLUMNS, visits);
            int number = (pass - 1) * 25 * COLUMNS;
            for (ChunkData data : chunks) {
                for (int when : lastVisit.get(data)) {
                    assertEquals(++number, when);
                }
            }
        }
    }

    /** A dry chunk is done after one pass, one with a single wet column never. */
    @Test
    void dryChunksCostOnlyOnce() {
        for (int i = 0; i < 24; i++) {
            chunks.add(chunk(false));
        }
        ChunkData lake = chunk(false);
        wet.get(lake)[77] = true;
        chunks.add(lake);
        for (int tick = 0; tick < 25 * COLUMNS / EFFORT + 1; tick++) {
            run(EFFORT);
        }
        int before = visits;
        run(10 * (COLUMNS - 1 + ColumnRunner.WET));
        assertEquals(10 * COLUMNS, visits - before, 1);
        chunks.remove(lake);
        assertEquals(1000, run(1000), 0);
    }

    /** The second runner finds water written silently into a dry chunk, then the first one takes over again. */
    @Test
    void aSecondOneRunsThroughTheDryOnes() {
        ColumnRunner dryRunner = ColumnRunner.forDry(this::check, () -> false);
        ChunkData lake = chunk(false);
        for (int i = 0; i < 24; i++) {
            chunks.add(chunk(false));
        }
        chunks.add(lake);
        assertEquals(1, dryRunner.run(chunks, chunks::contains, 1));
        assertEquals(1000, run(25 * COLUMNS + 1000));
        wet.get(lake)[77] = true;
        assertEquals(1000, run(1000));
        int ticks = 0;
        while (lake.columns.isDry()) {
            dryRunner.run(chunks, chunks::contains, 1);
            ticks++;
        }
        assertTrue(ticks <= 25 * COLUMNS, "only after " + ticks + " ticks");
        int before = lastVisit.get(lake)[77];
        assertEquals(0, run(COLUMNS - 1 + ColumnRunner.WET));
        assertTrue(lastVisit.get(lake)[77] > before);
    }

    /** If it is not enough for a wet column, it saves up. On average exactly what it gets comes out. */
    @Test
    void savesUpWithLittleEffort() {
        chunks.add(chunk(true));
        for (int tick = 0; tick < 1600; tick++) {
            run(1);
        }
        assertEquals(1600 / ColumnRunner.WET, visits);
    }

    /** If the time is not enough in any tick, it still goes on one after the other, and nothing piles up. */
    @Test
    void stopsWhenTheTimeIsUp() {
        ChunkData data = chunk(true);
        chunks.add(data);
        for (int tick = 1; tick <= 100; tick++) {
            deadline = tick * 2;
            assertEquals(0, run(EFFORT));
            assertEquals(tick * 2, visits);
        }
        for (int column = 0; column < 200; column++) {
            assertEquals(column + 1, lastVisit.get(data)[column]);
        }
        deadline = Integer.MAX_VALUE;
        run(EFFORT);
        assertEquals(204, visits);
    }

    @Test
    void withoutChunksEverythingRemains() {
        assertEquals(EFFORT, run(EFFORT));
        chunks.add(chunk(false));
        assertEquals(1000 - COLUMNS, run(1000));
        assertEquals(1000, run(1000));
    }

    /**
     * The player runs around, chunks keep coming and going. Before a column that is always included has its turn, every
     * other one in the world has its turn at most once.
     */
    @Test
    void whoeverStaysAlwaysGetsAnotherTurn() {
        Random random = new Random(9);
        ChunkData[] world = new ChunkData[100];
        Arrays.setAll(world, i -> chunk(true));
        Map<ChunkData, Integer> includedSince = new IdentityHashMap<>();
        int x = 2;
        int z = 2;
        for (int step = 0; step < 3000; step++) {
            x = Math.max(2, Math.min(7, x + random.nextInt(3) - 1));
            z = Math.max(2, Math.min(7, z + random.nextInt(3) - 1));
            Set<ChunkData> nextChunks = new LinkedHashSet<>();
            for (int i = 0; i < 25; i++) {
                nextChunks.add(world[(z - 2 + i / 5) * 10 + x - 2 + i % 5]);
            }
            chunks.retainAll(nextChunks);
            includedSince.keySet()
                .retainAll(nextChunks);
            for (ChunkData data : nextChunks) {
                if (chunks.add(data)) {
                    includedSince.put(data, visits);
                }
            }
            for (int tick = 0; tick < 60; tick++) {
                run(EFFORT);
            }
            for (ChunkData data : chunks) {
                int oldest = Arrays.stream(lastVisit.get(data))
                    .min()
                    .getAsInt();
                int waited = visits - Math.max(oldest, includedSince.get(data));
                assertTrue(waited <= world.length * COLUMNS, "waiting for " + waited + " visits");
            }
        }
    }
}
