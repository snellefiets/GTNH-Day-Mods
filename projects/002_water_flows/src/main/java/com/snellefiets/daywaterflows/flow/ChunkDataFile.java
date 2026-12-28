package com.snellefiets.daywaterflows.flow;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

/** How the data of a chunk is written into its file. Worlds are full of these names, so none of them may change. */
final class ChunkDataFile {

    static final int VERSION = 1;

    static final String VERSION_KEY = "Version";
    static final String READY = "Ready";
    static final String SEAL_NUMBER = "SealNumber";
    static final String SEAL_MISSING = "SealMissing";
    static final String ACTIVE = "Active";
    static final String WAITING = "Waiting";
    static final String LEFTOVERS = "Leftovers";
    static final String LEFTOVER_NAME = "Name";
    static final String LEFTOVER_SPOT = "Spot";
    static final String LEFTOVER_STEPS = "Steps";
    static final String LEFTOVER_MAY_RISE = "MayRise";

    private ChunkDataFile() {}

    /** Apart from the version only what is not empty. */
    static NBTTagCompound write(ChunkData data) {
        NBTTagCompound file = new NBTTagCompound();
        file.setByte(VERSION_KEY, (byte) VERSION);
        writeList(file, READY, ready(data));
        if (data.sealNumber() != 0) {
            file.setInteger(SEAL_NUMBER, data.sealNumber());
        }
        writeList(file, SEAL_MISSING, sealMissing(data));
        NBTTagCompound active = active(data);
        if (!active.hasNoTags()) {
            file.setTag(ACTIVE, active);
        }
        writeList(file, LEFTOVERS, leftovers(data.leftovers));
        if (data.waitingSides() != 0) {
            file.setByte(WAITING, (byte) data.waitingSides());
        }
        return file;
    }

    private static void writeList(NBTTagCompound file, String name, NBTTagList list) {
        if (list.tagCount() > 0) {
            file.setTag(name, list);
        }
    }

    private static NBTTagList ready(ChunkData data) {
        NBTTagList names = new NBTTagList();
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            if (data.isReady(liquid)) {
                names.appendTag(new NBTTagString(liquid.name));
            }
        }
        return names;
    }

    private static NBTTagList sealMissing(ChunkData data) {
        NBTTagList names = new NBTTagList();
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            if (data.isSealMissing(liquid)) {
                names.appendTag(new NBTTagString(liquid.name));
            }
        }
        return names;
    }

    private static NBTTagCompound active(ChunkData data) {
        NBTTagCompound active = new NBTTagCompound();
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            ActiveSpots spots = data.active(liquid);
            if (spots != null && spots.count() > 0) {
                active.setIntArray(liquid.name, spots.list());
            }
        }
        return active;
    }

    private static NBTTagList leftovers(ChunkLeftovers leftovers) {
        NBTTagList list = leftovers.foreign();
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            for (int spot : leftovers.spots(liquid)) {
                NBTTagCompound entry = leftover(liquid.name, spot, leftovers.steps(liquid, spot));
                entry.setBoolean(LEFTOVER_MAY_RISE, leftovers.mayRise(liquid, spot));
                list.appendTag(entry);
            }
        }
        return list;
    }

    /** It must not rise there. */
    static NBTTagCompound leftover(String liquid, int spot, int steps) {
        NBTTagCompound entry = new NBTTagCompound();
        entry.setString(LEFTOVER_NAME, liquid);
        entry.setInteger(LEFTOVER_SPOT, spot);
        entry.setInteger(LEFTOVER_STEPS, steps);
        entry.setBoolean(LEFTOVER_MAY_RISE, false);
        return entry;
    }
}
