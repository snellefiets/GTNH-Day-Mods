package com.snellefiets.daywaterflows.flow;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

/**
 * Reads what {@link ChunkDataFile} has written. If something in it is of no use, only that is lost and everything else
 * stays.
 */
final class ChunkDataReader {

    private static final boolean MISSING = true;

    final ChunkData data = new ChunkData();
    private final NBTTagCompound file;
    private boolean hasUnknownLiquid;
    private int invalidEntries;
    private int lostSteps;

    /** @throws IllegalArgumentException if this was never written by the mod */
    ChunkDataReader(NBTTagCompound file) {
        this.file = file;
        if (version() < 1) {
            throw new IllegalArgumentException("no version");
        }
        readReady();
        data.setSealNumber(file.getInteger(ChunkDataFile.SEAL_NUMBER));
        readSealMissing();
        readActive();
        readLeftovers();
        data.setWaitingSides(file.getByte(ChunkDataFile.WAITING));
        if (isNewer()) {
            // Nobody knows what else it says about the sealing, but the mod has been here
            data.markReady();
        }
    }

    private int version() {
        return file.getByte(ChunkDataFile.VERSION_KEY);
    }

    /** Was it written by a later version of the mod? */
    boolean isNewer() {
        return version() > ChunkDataFile.VERSION;
    }

    /** Was a liquid sealed here that is not on the list anymore? */
    boolean hasUnknownLiquid() {
        return hasUnknownLiquid;
    }

    /** This many entries were of no use. */
    int invalidEntries() {
        return invalidEntries;
    }

    /** This many steps were waiting for room in them. */
    int lostSteps() {
        return lostSteps;
    }

    private void readReady() {
        NBTTagList names = file.getTagList(ChunkDataFile.READY, Constants.NBT.TAG_STRING);
        for (int i = 0; i < names.tagCount(); i++) {
            FlowingLiquid liquid = FlowingLiquids.of(names.getStringTagAt(i));
            if (liquid == null) {
                hasUnknownLiquid = true;
            } else {
                data.markReady(1 << liquid.index);
            }
        }
    }

    private void readSealMissing() {
        NBTTagList names = file.getTagList(ChunkDataFile.SEAL_MISSING, Constants.NBT.TAG_STRING);
        for (int i = 0; i < names.tagCount(); i++) {
            FlowingLiquid liquid = FlowingLiquids.of(names.getStringTagAt(i));
            if (liquid != null) {
                data.setSealMissing(liquid, MISSING);
            }
        }
    }

    private void readActive() {
        NBTTagCompound active = file.getCompoundTag(ChunkDataFile.ACTIVE);
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            wake(liquid, active.getIntArray(liquid.name));
        }
    }

    private void wake(FlowingLiquid liquid, int[] spots) {
        for (int spot : spots) {
            if (isSpot(spot)) {
                data.wake(liquid, spot);
            } else {
                invalidEntries++;
            }
        }
    }

    private void readLeftovers() {
        NBTTagList list = file.getTagList(ChunkDataFile.LEFTOVERS, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            FlowingLiquid liquid = FlowingLiquids.of(entry.getString(ChunkDataFile.LEFTOVER_NAME));
            if (liquid == null) {
                data.leftovers.keepForeign((NBTTagCompound) entry.copy());
            } else {
                readLeftover(liquid, entry);
            }
        }
    }

    private void readLeftover(FlowingLiquid liquid, NBTTagCompound entry) {
        int spot = entry.getInteger(ChunkDataFile.LEFTOVER_SPOT);
        int steps = entry.getInteger(ChunkDataFile.LEFTOVER_STEPS);
        if (isSpot(spot) && steps > 0) {
            data.leftovers.change(liquid, spot, steps);
            data.leftovers.setMayRise(liquid, spot, entry.getBoolean(ChunkDataFile.LEFTOVER_MAY_RISE));
        } else {
            invalidEntries++;
            lostSteps += Math.max(0, steps);
        }
    }

    private static boolean isSpot(int spot) {
        return spot >= 0 && spot < ChunkData.SPOTS;
    }
}
