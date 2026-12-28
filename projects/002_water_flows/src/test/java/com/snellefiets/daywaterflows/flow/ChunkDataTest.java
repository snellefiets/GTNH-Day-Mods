package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ChunkDataTest {

    private static final FlowingLiquid WATER = new FlowingLiquid(0, "water", null, null, () -> 5, true);
    private static final FlowingLiquid OIL = new FlowingLiquid(1, "oil", null, null, () -> 7, false);

    @BeforeAll
    static void twoLiquids() {
        FlowingLiquids.set(WATER, OIL);
    }

    private static ChunkData read(NBTTagCompound file) {
        return new ChunkDataReader(file).data;
    }

    @Test
    void writtenAndReadIsTheSame() {
        Random random = new Random(3);
        for (int attempt = 0; attempt < 100; attempt++) {
            ChunkData data = new ChunkData();
            for (int i = random.nextInt(500); i > 0; i--) {
                data.wake(random.nextBoolean() ? WATER : OIL, random.nextInt(ChunkData.SPOTS));
            }
            for (int side = 0; side < Sides.COUNT; side++) {
                if (random.nextBoolean()) {
                    data.waitAt(side);
                }
            }
            ChunkData read = read(ChunkDataFile.write(data));
            assertEquals(data.activeCount(), read.activeCount());
            assertEquals(ChunkDataFile.write(data), ChunkDataFile.write(read));
            for (int side = 0; side < Sides.COUNT; side++) {
                assertEquals(data.isWaitingAt(side), read.isWaitingAt(side));
            }
        }
    }

    @Test
    void remembersWhichLiquidIsReady() {
        ChunkData data = new ChunkData();
        assertFalse(data.isReady());
        data = read(ChunkDataFile.write(data));
        assertFalse(data.isReady(WATER) || data.isReady(OIL));
        data.markReady();
        data = read(ChunkDataFile.write(data));
        assertTrue(data.isReady(WATER) && data.isReady(OIL) && data.isReady());
        // If one is added later, only that one is missing
        FlowingLiquids.set(WATER);
        NBTTagCompound onlyWater = ChunkDataFile.write(read(ChunkDataFile.write(data)));
        twoLiquids();
        data = read(onlyWater);
        assertTrue(data.isReady(WATER));
        assertFalse(data.isReady(OIL) || data.isReady());
    }

    /** Also the corners of the chunk, at the very bottom and at the very top. */
    @Test
    void everySpotComesOutAgain() {
        for (int y : new int[] { 0, 1, 63, 254, 255 }) {
            for (int x : new int[] { 0, 7, 15 }) {
                for (int z : new int[] { 0, 8, 15 }) {
                    int spot = ChunkData.spot(x, y, z);
                    assertArrayEquals(
                        new int[] { x, y, z },
                        new int[] { ChunkData.x(spot), ChunkData.y(spot), ChunkData.z(spot) });
                    // Negative coordinates end up at the same spot of their chunk
                    assertEquals(spot, ChunkData.spot(x - 16 * 5, y, z - 16 * 9));
                }
            }
        }
    }

    /** If the number is missing as in every world up to 0.3.0, it is 0. */
    @Test
    void remembersWhenItWasLastSealed() {
        ChunkData data = new ChunkData();
        assertTrue(data.isUntouched());
        data.markReady();
        assertFalse(data.isUntouched());
        assertFalse(
            ChunkDataFile.write(data)
                .hasKey("SealNumber"));
        assertEquals(0, read(ChunkDataFile.write(data)).sealNumber());
        data.setSealNumber(3);
        assertEquals(3, read(ChunkDataFile.write(data)).sealNumber());
    }

    @Test
    void aRestingChunkWritesAlmostNothing() {
        NBTTagCompound nbt = ChunkDataFile.write(new ChunkData());
        assertEquals(
            1,
            nbt.func_150296_c()
                .size());
        assertTrue(nbt.hasKey("Version"));
    }

    /** What is not yet calculated in the current round is saved along. */
    @Test
    void theCurrentRoundIsSavedToo() {
        ChunkData data = new ChunkData();
        data.wake(WATER, 10);
        data.wake(WATER, 20);
        assertArrayEquals(
            new char[] { 10, 20 },
            data.active(WATER)
                .nextRound());
        assertTrue(
            data.active(WATER)
                .take(10));
        assertArrayEquals(
            new int[] { 20 },
            read(ChunkDataFile.write(data)).active(WATER)
                .list());
    }

    /**
     * If a chunk is unloaded in the middle of the round and loaded again, only those get a turn that have not had one.
     */
    @Test
    void afterLoadingAllAreQueuedAgain() {
        ChunkData data = new ChunkData();
        data.wake(WATER, 10);
        data.wake(WATER, 20);
        data.active(WATER)
            .nextRound();
        data.active(WATER)
            .take(10);
        data.wake(WATER, 30);
        data.active(WATER)
            .queueAll();
        assertArrayEquals(
            new char[] { 20, 30 },
            data.active(WATER)
                .nextRound());
        assertFalse(
            data.active(WATER)
                .take(10));
    }

    @Test
    void leftoversAddUp() {
        ChunkData data = new ChunkData();
        assertTrue(data.leftovers.isEmpty());
        assertEquals(0, data.leftovers.spots(WATER).length);
        data.leftovers.change(WATER, 10, 5);
        data.leftovers.change(OIL, 10, 1);
        data.leftovers.change(WATER, 20, 8);
        data.leftovers.change(WATER, 10, 8);
        assertEquals(13, data.leftovers.steps(WATER, 10));
        assertEquals(21, data.leftovers.sum(WATER));
        assertEquals(1, data.leftovers.sum(OIL));
        assertArrayEquals(new int[] { 10, 20 }, data.leftovers.spots(WATER));
        data.leftovers.change(WATER, 10, -13);
        assertArrayEquals(new int[] { 20 }, data.leftovers.spots(WATER));
        data.leftovers.change(WATER, 20, -8);
        assertFalse(data.leftovers.isEmpty());
        data.leftovers.change(OIL, 10, -1);
        assertTrue(data.leftovers.isEmpty());
        assertFalse(
            ChunkDataFile.write(data)
                .hasKey("Leftovers"));
    }

    /** The last thing that happened there decides. Without a leftover there is nothing to remember. */
    @Test
    void aLeftoverMayRiseOrNot() {
        ChunkData data = new ChunkData();
        data.leftovers.setMayRise(WATER, 10, false);
        assertTrue(data.leftovers.isEmpty());
        data.leftovers.change(WATER, 20, 1);
        data.leftovers.setMayRise(WATER, 10, false);
        assertArrayEquals(new int[] { 20 }, data.leftovers.spots(WATER));
        data.leftovers.change(WATER, 20, -1);
        data.leftovers.change(WATER, 10, 5);
        assertTrue(data.leftovers.mayRise(WATER, 10));
        data.leftovers.setMayRise(WATER, 10, false);
        data.leftovers.change(WATER, 10, 3);
        assertFalse(data.leftovers.mayRise(WATER, 10));
        assertEquals(8, data.leftovers.steps(WATER, 10));
        assertTrue(data.leftovers.mayRise(OIL, 10) && data.leftovers.mayRise(WATER, 11));
        data.leftovers.setMayRise(WATER, 10, true);
        assertTrue(data.leftovers.mayRise(WATER, 10));
        assertEquals(8, data.leftovers.steps(WATER, 10));
        data.leftovers.setMayRise(WATER, 10, false);
        data.leftovers.change(WATER, 10, -8);
        assertTrue(data.leftovers.isEmpty());
        data.leftovers.change(WATER, 10, 1);
        assertTrue(data.leftovers.mayRise(WATER, 10));
    }

    @Test
    void leftoversAreSaved() {
        Random random = new Random(5);
        for (int attempt = 0; attempt < 100; attempt++) {
            ChunkData data = new ChunkData();
            for (int i = random.nextInt(100); i > 0; i--) {
                FlowingLiquid liquid = random.nextBoolean() ? WATER : OIL;
                int spot = random.nextInt(ChunkData.SPOTS);
                data.leftovers.change(liquid, spot, 1 + random.nextInt(20));
                data.leftovers.setMayRise(liquid, spot, random.nextBoolean());
            }
            ChunkData read = read(ChunkDataFile.write(data));
            for (FlowingLiquid liquid : FlowingLiquids.all()) {
                assertArrayEquals(data.leftovers.spots(liquid), read.leftovers.spots(liquid));
                assertEquals(data.leftovers.sum(liquid), read.leftovers.sum(liquid));
                for (int spot : data.leftovers.spots(liquid)) {
                    assertEquals(data.leftovers.mayRise(liquid, spot), read.leftovers.mayRise(liquid, spot));
                }
            }
            assertEquals(ChunkDataFile.write(data), ChunkDataFile.write(read));
        }
    }

    /** If someone takes a liquid off the list, its leftovers wait until it is on it again. */
    @Test
    void foreignLeftoversAreKept() {
        ChunkData data = new ChunkData();
        data.leftovers.change(WATER, 1, 3);
        data.leftovers.change(OIL, 2, 4);
        NBTTagCompound withBoth = ChunkDataFile.write(data);
        FlowingLiquids.set(WATER);
        ChunkData onlyWater = read(withBoth);
        assertEquals(3, onlyWater.leftovers.sum(WATER));
        NBTTagCompound again = ChunkDataFile.write(read(ChunkDataFile.write(onlyWater)));
        twoLiquids();
        data = read(again);
        assertEquals(3, data.leftovers.steps(WATER, 1));
        assertEquals(4, data.leftovers.steps(OIL, 2));
        assertEquals(4, data.leftovers.sum(OIL));
    }

    /** A chunk is only dry when all columns were. If something is added, that is over. */
    @Test
    void fullyDryMeansAllColumns() {
        ChunkData data = new ChunkData();
        long visit = data.columns.visit();
        for (int column = 0; column < 256; column++) {
            assertEquals(column, data.columns.column());
            assertFalse(data.columns.isDry());
            assertEquals(column == 255, data.columns.columnDone(false));
        }
        assertEquals(0, data.columns.column());
        assertTrue(data.columns.isDry() && data.columns.visit() > visit);
        data.wake(WATER, 10);
        assertFalse(data.columns.isDry());
        for (int column = 0; column < 300; column++) {
            data.columns.columnDone(column == 100);
            assertFalse(data.columns.isDry());
        }
    }

    /** For the control ticker whatever stands still is dry. If it runs again, it has to look once more. */
    @Test
    void afterSwitchingOverDryNoLongerCounts() {
        ChunkData data = new ChunkData();
        for (int column = 0; column < 256; column++) {
            data.columns.columnDone(false);
        }
        assertTrue(data.columns.isDry());
        data.columns.lookAgain();
        assertFalse(data.columns.isDry());
    }
}
