package com.snellefiets.daylib.tickbreak;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;

/** The countdown, one for the whole world with all dimensions. Saved in data/daylib_tickbreak.dat. */
public final class TickbreakData extends WorldSavedData {

    private static final String NAME = "daylib_tickbreak";

    public final TickbreakClock clock = new TickbreakClock();

    /** Minecraft calls this when it loads the file. */
    public TickbreakData(String name) {
        super(name);
    }

    public static TickbreakData of(MinecraftServer server) {
        MapStorage storage = server.worldServerForDimension(0).mapStorage;
        TickbreakData data = (TickbreakData) storage.loadData(TickbreakData.class, NAME);
        if (data == null) {
            data = new TickbreakData(NAME);
            storage.setData(NAME, data);
        }
        return data;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        clock.load(tag.getInteger("TicksLeft"), tag.getBoolean("Announced"));
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setInteger("TicksLeft", clock.ticksLeft());
        tag.setBoolean("Announced", clock.isAnnounced());
    }
}
