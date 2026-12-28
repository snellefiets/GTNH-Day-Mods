package com.snellefiets.daywaterflows.flow;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap;

/** The steps in a chunk for which there is no room right now, by liquid and spot. */
public final class ChunkLeftovers {

    private static final int[] NONE = {};

    /**
     * Per liquid the steps at a spot, times two. Add 1 if they must not rise there. {@code null} means: none.
     */
    private final Int2IntLinkedOpenHashMap[] steps = new Int2IntLinkedOpenHashMap[FlowingLiquids.all().length];
    /** Of liquids that are not on the list anymore, just as they stand in the file. Maybe they come back. */
    private final NBTTagList foreign = new NBTTagList();
    private final Runnable onChange;

    ChunkLeftovers(Runnable onChange) {
        this.onChange = onChange;
    }

    /** This many steps are waiting for room at this spot. */
    public int steps(FlowingLiquid liquid, int spot) {
        Int2IntLinkedOpenHashMap here = steps[liquid.index];
        return here == null ? 0 : here.get(spot) >> 1;
    }

    /** May they also look for a place above their spot? */
    public boolean mayRise(FlowingLiquid liquid, int spot) {
        Int2IntLinkedOpenHashMap here = steps[liquid.index];
        return here == null || (here.get(spot) & 1) == 0;
    }

    /** Only holds as long as something is waiting there. */
    public void setMayRise(FlowingLiquid liquid, int spot, boolean mayRise) {
        int waiting = steps(liquid, spot);
        if (waiting > 0 && mayRise != mayRise(liquid, spot)) {
            steps[liquid.index].put(spot, waiting << 1 | (mayRise ? 0 : 1));
            onChange.run();
        }
    }

    /** Several at one spot are added up. */
    public void change(FlowingLiquid liquid, int spot, int by) {
        if (by == 0) {
            return;
        }
        if (steps[liquid.index] == null) {
            steps[liquid.index] = new Int2IntLinkedOpenHashMap();
        }
        Int2IntLinkedOpenHashMap here = steps[liquid.index];
        int value = here.get(spot) + (by << 1);
        if (value > 1) {
            here.put(spot, value);
        } else {
            here.remove(spot);
        }
        onChange.run();
    }

    /** A copy. So something may change while someone goes through it. */
    public int[] spots(FlowingLiquid liquid) {
        Int2IntLinkedOpenHashMap here = steps[liquid.index];
        return here == null ? NONE
            : here.keySet()
                .toIntArray();
    }

    public boolean isEmpty() {
        for (Int2IntLinkedOpenHashMap here : steps) {
            if (here != null && !here.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** All steps of this liquid that are waiting for room here. */
    public int sum(FlowingLiquid liquid) {
        int sum = 0;
        for (int spot : spots(liquid)) {
            sum += steps(liquid, spot);
        }
        return sum;
    }

    /** This liquid is not on the list right now. If it is put on it again, it looks for a place. */
    public void rememberForeign(String name, int spot, int waiting) {
        keepForeign(ChunkDataFile.leftover(name, spot, waiting));
        onChange.run();
    }

    /** @param entry as it stands in the file */
    void keepForeign(NBTTagCompound entry) {
        foreign.appendTag(entry);
    }

    /** A copy, for the file. */
    NBTTagList foreign() {
        return (NBTTagList) foreign.copy();
    }
}
