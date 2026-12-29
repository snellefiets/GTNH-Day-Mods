package com.snellefiets.daylib.tickday;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;

/** The countdown, one for the whole world with all dimensions. */
public final class TickDayData extends WorldSavedData {

    /** File name in the save, never change it. */
    private static final String NAME = "daylib_tickbreak";
    private static final String TICKS_LEFT = "TicksLeft";

    public final TickDayClock clock = new TickDayClock();

    /** Minecraft calls this when it loads the file. */
    public TickDayData(String name) {
        super(name);
    }

    public static TickDayData of(MinecraftServer server) {
        MapStorage storage = server.worldServerForDimension(0).mapStorage;
        TickDayData data = (TickDayData) storage.loadData(TickDayData.class, NAME);
        if (data == null) {
            data = new TickDayData(NAME);
            storage.setData(NAME, data);
        }
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        clock.load(tag.getInteger(TICKS_LEFT));
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setInteger(TICKS_LEFT, clock.ticksLeft());
    }
}
