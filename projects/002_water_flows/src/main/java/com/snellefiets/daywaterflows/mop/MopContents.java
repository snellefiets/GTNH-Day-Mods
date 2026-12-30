package com.snellefiets.daywaterflows.mop;

import net.minecraft.nbt.NBTTagCompound;

import com.snellefiets.daylib.api.WorldLiquid;
import com.snellefiets.daywaterflows.pipe.Counterpart;

/** What is in a mop bucket: at most one full block in steps, always only one liquid. Never changes. */
public final class MopContents {

    static final int CAPACITY = WorldLiquid.STEPS_PER_BLOCK;
    static final MopContents EMPTY = new MopContents(null, 0);

    private static final String LIQUID = "Liquid";
    private static final String STEPS = "Steps";

    /** Name as in Forge. {@code null} if it is empty. */
    public final String liquid;
    public final int steps;

    private MopContents(String liquid, int steps) {
        this.liquid = liquid;
        this.steps = steps;
    }

    /** What cannot be like this, for example from someone else's save, becomes empty or full. */
    static MopContents of(String liquid, int steps) {
        return steps <= 0 || liquid == null || liquid.isEmpty() ? EMPTY
            : new MopContents(liquid, Math.min(steps, CAPACITY));
    }

    /** @param nbt of the item, {@code null} if it has none */
    static MopContents read(NBTTagCompound nbt) {
        return nbt == null ? EMPTY : of(nbt.getString(LIQUID), nbt.getByte(STEPS));
    }

    /** An empty one leaves no trace. */
    void write(NBTTagCompound nbt) {
        if (isEmpty()) {
            nbt.removeTag(LIQUID);
            nbt.removeTag(STEPS);
        } else {
            nbt.setString(LIQUID, liquid);
            nbt.setByte(STEPS, (byte) steps);
        }
    }

    boolean isEmpty() {
        return steps == 0;
    }

    boolean isFull() {
        return room() == 0;
    }

    public int liters() {
        return steps * WorldLiquid.LITERS_PER_STEP;
    }

    /** This many steps still fit in. */
    int room() {
        return CAPACITY - steps;
    }

    /** Does at least one more step of it fit in? */
    boolean fits(String name) {
        return isEmpty() || room() > 0 && liquid.equals(name);
    }

    /** Only ask if it {@link #fits}. */
    MopContents plus(String name, int added) {
        return of(name, steps + added);
    }

    MopContents minus(int removed) {
        return of(liquid, steps - removed);
    }

    /** Step by step, until the tank takes no more. */
    MopContents pouredInto(Counterpart tank) {
        int left = steps;
        while (left > 0 && tank.accept(liquid)) {
            left--;
        }
        return left == steps ? this : of(liquid, left);
    }
}
