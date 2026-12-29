package com.snellefiets.daylib.tickday;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

class TickDayDataTest {

    @Test
    void savedAndLoadedItIsTheSame() {
        TickDayData data = new TickDayData("test");
        data.clock.set(12_345);
        NBTTagCompound saved = new NBTTagCompound();
        data.writeToNBT(saved);
        TickDayData loaded = new TickDayData("test");
        loaded.readFromNBT(saved);
        assertEquals(12_345, loaded.clock.ticksLeft());
    }

    @Test
    void worldsFromBefore0190GoOnWhereTheyWere() {
        NBTTagCompound saved = new NBTTagCompound();
        saved.setInteger("TicksLeft", 12_000);
        saved.setBoolean("Announced", true);
        TickDayData loaded = new TickDayData("test");
        loaded.readFromNBT(saved);
        assertEquals(12_000, loaded.clock.ticksLeft());
    }
}
