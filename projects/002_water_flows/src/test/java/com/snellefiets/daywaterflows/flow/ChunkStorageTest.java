package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.chunk.Chunk;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ChunkStorageTest {

    private static final FlowingLiquid WATER = new FlowingLiquid(0, "water", null, null, () -> 5, true);
    private static final FlowingLiquid OIL = new FlowingLiquid(1, "oil", null, null, () -> 7, false);

    private final ChunkStorage storage = new ChunkStorage();

    @BeforeAll
    static void onlyWater() {
        FlowingLiquids.set(WATER);
    }

    private ChunkData read(NBTTagCompound entry) {
        return storage.of(loaded(entry));
    }

    private Chunk loaded(NBTTagCompound entry) {
        Chunk chunk = new Chunk(null, 3, -4);
        NBTTagCompound file = new NBTTagCompound();
        if (entry != null) {
            file.setTag("daywaterflows", entry);
        }
        storage.read(chunk, file);
        return chunk;
    }

    @Test
    void withoutDataAChunkIsNew() {
        assertFalse(read(null).isReady());
    }

    @Test
    void savedWhileSealingMeansNotReadyYet() {
        assertFalse(read(ChunkDataFile.write(new ChunkData())).isReady());
    }

    /** Otherwise everything that is flowing there in the meantime would disappear at the second sealing. */
    @Test
    void unreadableMeansSealed() {
        ChunkData data = read(new NBTTagCompound());
        assertTrue(data.isReady());
        assertEquals(0, data.activeCount());
    }

    @Test
    void writtenAndReadIsTheSame() {
        Chunk chunk = new Chunk(null, 0, 0);
        ChunkData data = storage.of(chunk);
        data.markReady();
        data.wake(WATER, 77);
        NBTTagCompound file = new NBTTagCompound();
        storage.write(chunk, file);
        ChunkData again = read(file.getCompoundTag("daywaterflows"));
        assertTrue(again.isReady());
        assertEquals(1, again.activeCount());
    }

    /** Creosote in a pipe that someone breaks after creosote was struck off the list. */
    @Test
    void whatIsNotOnTheListWaitsUntilItIsBack() {
        FlowingLiquids.set(WATER);
        Chunk chunk = new Chunk(null, 0, 0);
        ChunkData data = storage.of(chunk);
        data.chunk = chunk;
        chunk.isModified = false;
        data.leftovers.rememberForeign(OIL.name, ChunkData.spot(3, 64, 5), 1);
        assertTrue(chunk.isModified);
        assertTrue(data.leftovers.isEmpty());
        NBTTagCompound once = ChunkDataFile.write(read(ChunkDataFile.write(data)));
        FlowingLiquids.set(WATER, OIL);
        ChunkData again = read(once);
        assertFalse(again.leftovers.isEmpty());
        assertEquals(1, again.leftovers.steps(OIL, ChunkData.spot(3, 64, 5)));
        onlyWater();
    }

    /**
     * As long as a liquid is switched off, it flows like in Minecraft, after that it has to start anew here. Minecraft
     * only writes chunks that have changed.
     */
    @Test
    void aSwitchedOffOneIsNoLongerReady() {
        FlowingLiquids.set(WATER, OIL);
        ChunkData data = new ChunkData();
        data.markReady();
        data.wake(OIL, 5);
        NBTTagCompound withBoth = ChunkDataFile.write(data);
        assertFalse(loaded(withBoth).isModified);
        onlyWater();
        Chunk chunk = loaded(withBoth);
        assertTrue(chunk.isModified);
        assertTrue(
            storage.of(chunk)
                .isReady());
        NBTTagCompound onlyWater = ChunkDataFile.write(storage.of(chunk));
        assertFalse(loaded(onlyWater).isModified);
        FlowingLiquids.set(WATER, OIL);
        data = read(onlyWater);
        assertTrue(data.isReady(WATER));
        assertFalse(data.isReady(OIL));
        assertEquals(0, data.activeCount());
        onlyWater();
    }
}
