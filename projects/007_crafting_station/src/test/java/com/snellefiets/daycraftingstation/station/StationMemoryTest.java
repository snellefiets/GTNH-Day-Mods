package com.snellefiets.daycraftingstation.station;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import org.junit.jupiter.api.Test;

/** The names and the format in the saved world never change. */
class StationMemoryTest {

    private static TestBench twoChests() {
        TestBench p = new TestBench();
        p.chest(1, 0, 0);
        p.chest(-1, 1, -1);
        return p;
    }

    @Test
    void whatOlderVersionsSavedStillCounts() {
        TestBench p = twoChests();
        NBTTagCompound station = new NBTTagCompound();
        station.setInteger("dim", 0);
        station.setInteger("x", TestBench.X);
        station.setInteger("y", TestBench.Y);
        station.setInteger("z", TestBench.Z);
        station.setByteArray("tab", new byte[] { -1, 1, -1 });
        station.setByteArray("main", new byte[] { 1, 0, 0 });
        NBTTagList stations = new NBTTagList();
        stations.appendTag(station);
        NBTTagCompound mod = new NBTTagCompound();
        mod.setTag("stations", stations);
        NBTTagCompound persisted = new NBTTagCompound();
        persisted.setTag("daycraftingstation", mod);
        p.server.getEntityData()
            .setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
        p.open();
        assertEquals(p.storageAt(-1, 1, -1), p.onClient.openTab());
        assertEquals(p.storageAt(1, 0, 0), p.onClient.mainChest());
    }

    @Test
    void savedTheWayOlderVersionsReadIt() {
        TestBench p = twoChests();
        p.open();
        p.selectTab(p.storageAt(-1, 1, -1));
        p.selectMainChest(p.storageAt(1, 0, 0));
        NBTTagCompound station = p.server.getEntityData()
            .getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG)
            .getCompoundTag("daycraftingstation")
            .getTagList("stations", 10)
            .getCompoundTagAt(0);
        assertEquals("[-1, 1, -1]", java.util.Arrays.toString(station.getByteArray("tab")));
        assertEquals("[1, 0, 0]", java.util.Arrays.toString(station.getByteArray("main")));
        assertEquals(TestBench.X, station.getInteger("x"));
        assertEquals(TestBench.Y, station.getInteger("y"));
        assertEquals(TestBench.Z, station.getInteger("z"));
        assertEquals(0, station.getInteger("dim"));
    }
}
