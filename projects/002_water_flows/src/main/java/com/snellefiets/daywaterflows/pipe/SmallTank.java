package com.snellefiets.daywaterflows.pipe;

import net.minecraft.nbt.NBTTagCompound;

import com.snellefiets.daylib.api.WorldLiquid;

/** The small tank in intake and outlet, in liters. */
final class SmallTank {

    static final int CAPACITY = 1000;

    private static final String LITERS = "Liters";
    private static final String LIQUID = "Liquid";

    private String liquid;
    private int liters;

    int liters() {
        return liters;
    }

    /** Only these can stand in the world. What is left below a step cannot. */
    int wholeSteps() {
        return liters / WorldLiquid.LITERS_PER_STEP;
    }

    /** {@code null} if it is empty. */
    String liquid() {
        return liquid;
    }

    /** This much of it still fits in. Another one only when it is empty. */
    int room(String name) {
        return liters == 0 || name.equals(liquid) ? CAPACITY - liters : 0;
    }

    void add(String name, int amount) {
        set(name, liters + amount);
    }

    void remove(int amount) {
        set(liquid, liters - amount);
    }

    void empty() {
        set(null, 0);
    }

    private void set(String name, int newLiters) {
        liters = newLiters;
        liquid = newLiters == 0 ? null : name;
    }

    /** What cannot be like this becomes empty or full. */
    void read(NBTTagCompound nbt) {
        String name = nbt.getString(LIQUID);
        set(name, name.isEmpty() ? 0 : Math.max(0, Math.min(nbt.getInteger(LITERS), CAPACITY)));
    }

    /** An empty one leaves no trace. */
    void write(NBTTagCompound nbt) {
        if (liters > 0) {
            nbt.setInteger(LITERS, liters);
            nbt.setString(LIQUID, liquid);
        }
    }
}
