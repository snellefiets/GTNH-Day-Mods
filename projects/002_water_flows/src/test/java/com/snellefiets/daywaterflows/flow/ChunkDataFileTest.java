package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The names stand here once more as text, because worlds that already exist are full of them. */
class ChunkDataFileTest {

    private static final FlowingLiquid WATER = new FlowingLiquid(0, "water", null, null, () -> 5, true);
    private static final FlowingLiquid CREOSOTE = new FlowingLiquid(1, "creosote", null, null, () -> 7, true);

    /** Everything that a chunk of version 0.8.2 can hold. */
    private NBTTagCompound file;

    @BeforeAll
    static void twoLiquids() {
        FlowingLiquids.set(WATER, CREOSOTE);
    }

    @BeforeEach
    void fill() {
        file = new NBTTagCompound();
        file.setByte("Version", (byte) 1);
        NBTTagList ready = new NBTTagList();
        ready.appendTag(new NBTTagString("water"));
        file.setTag("Ready", ready);
        file.setInteger("SealNumber", 4);
        NBTTagCompound active = new NBTTagCompound();
        active.setIntArray("water", new int[] { 7, 300 });
        file.setTag("Active", active);
        NBTTagList leftovers = new NBTTagList();
        leftovers.appendTag(leftover("oil", 9, 2, false));
        leftovers.appendTag(leftover("water", 500, 12, true));
        leftovers.appendTag(leftover("water", 501, 3, false));
        file.setTag("Leftovers", leftovers);
        file.setByte("Waiting", (byte) 5);
    }

    private static NBTTagCompound leftover(String name, int spot, int steps, boolean mayRise) {
        NBTTagCompound entry = new NBTTagCompound();
        entry.setString("Name", name);
        entry.setInteger("Spot", spot);
        entry.setInteger("Steps", steps);
        entry.setBoolean("MayRise", mayRise);
        return entry;
    }

    private void add(NBTTagCompound leftover) {
        file.getTagList("Leftovers", 10)
            .appendTag(leftover);
    }

    private static void assertNothingIsMissing(ChunkData data) {
        assertTrue(data.isReady(WATER));
        assertEquals(4, data.sealNumber());
        assertArrayEquals(
            new int[] { 7, 300 },
            data.active(WATER)
                .list());
        assertEquals(12, data.leftovers.steps(WATER, 500));
        assertEquals(3, data.leftovers.steps(WATER, 501));
        assertTrue(data.leftovers.mayRise(WATER, 500));
        assertFalse(data.leftovers.mayRise(WATER, 501));
        assertEquals(5, data.waitingSides());
    }

    @Test
    void readsWhatIsThere() {
        ChunkDataReader reader = new ChunkDataReader(file);
        assertNothingIsMissing(reader.data);
        assertFalse(reader.data.isReady(CREOSOTE));
        assertFalse(reader.isNewer() || reader.hasUnknownLiquid());
        assertEquals(0, reader.invalidEntries());
        assertFalse(reader.data.isSealMissing(WATER) || reader.data.isSealMissing(CREOSOTE));
    }

    @Test
    void writesItInTheSameWay() {
        assertEquals(file, ChunkDataFile.write(new ChunkDataReader(file).data));
    }

    @Test
    void remembersWhichLiquidWasStandingStill() {
        ChunkData data = new ChunkDataReader(file).data;
        data.setSealMissing(CREOSOTE, true);
        NBTTagCompound written = ChunkDataFile.write(data);
        ChunkData again = new ChunkDataReader(written).data;
        assertTrue(again.isSealMissing(CREOSOTE));
        assertFalse(again.isSealMissing(WATER));
        again.setSealMissing(CREOSOTE, false);
        assertEquals(file, ChunkDataFile.write(again));
    }

    @Test
    void anInvalidSpotCostsOnlyItself() {
        NBTTagCompound active = file.getCompoundTag("Active");
        active.setIntArray("water", new int[] { -1, 7, ChunkData.SPOTS, 300 });
        add(leftover("water", -5, 6, true));
        add(leftover("water", ChunkData.SPOTS, 2, false));
        add(leftover("water", 40, 0, false));
        add(leftover("water", 41, -8, false));
        ChunkDataReader reader = new ChunkDataReader(file);
        assertNothingIsMissing(reader.data);
        assertEquals(6, reader.invalidEntries());
        assertEquals(8, reader.lostSteps());
        assertEquals(15, reader.data.leftovers.sum(WATER));
    }

    /** Whoever goes back to an older version keeps their water. */
    @Test
    void fromALaterVersionStaysWhatIsKnown() {
        file.setByte("Version", (byte) 9);
        file.setString("Unknown", "something new");
        ChunkDataReader reader = new ChunkDataReader(file);
        assertTrue(reader.isNewer());
        assertNothingIsMissing(reader.data);
        assertTrue(reader.data.isReady());
    }

    @Test
    void withoutAVersionItIsNotFromTheMod() {
        assertThrows(IllegalArgumentException.class, () -> new ChunkDataReader(new NBTTagCompound()));
    }

    @Test
    void anEmptyOneStaysEmpty() {
        NBTTagCompound empty = ChunkDataFile.write(new ChunkData());
        ChunkData data = new ChunkDataReader(empty).data;
        assertTrue(data.isUntouched() && data.leftovers.isEmpty());
        assertEquals(0, data.activeCount() + data.sealNumber() + data.waitingSides());
        assertEquals(empty, ChunkDataFile.write(data));
    }
}
