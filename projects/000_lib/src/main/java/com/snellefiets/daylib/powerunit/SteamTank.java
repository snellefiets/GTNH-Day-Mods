package com.snellefiets.daylib.powerunit;

import java.util.function.IntSupplier;

import net.minecraft.nbt.NBTTagCompound;

/**
 * How much steam the Steam Power Unit holds, and when it has used enough of it to hiss. Plain logic without a world, so
 * that it can be tested automatically.
 */
final class SteamTank {

    /** As everywhere in GregTech. */
    private static final int LITERS_PER_EU = 2;

    /** The names are in the save files and never change. */
    private static final String NBT_STEAM = "Dampf";
    private static final String NBT_VENTED = "Ablass";

    private final IntSupplier capacity;
    private final IntSupplier litersPerHiss;

    /** In L. */
    private int steam;
    /** In L, used up since the last hiss. */
    private int vented;

    /** Both in L. They are asked every time, because they can change while the game runs. */
    SteamTank(IntSupplier capacity, IntSupplier litersPerHiss) {
        this.capacity = capacity;
        this.litersPerHiss = litersPerHiss;
    }

    int steam() {
        return steam;
    }

    int capacity() {
        return capacity.getAsInt();
    }

    /** How much of the offered steam still fits, in L. */
    int roomFor(int offered) {
        return Math.max(0, Math.min(offered, capacity() - steam));
    }

    /** @param liters no more than {@link #roomFor} allows */
    void add(int liters) {
        steam += liters;
    }

    long availableEU() {
        return steam / LITERS_PER_EU;
    }

    /** @param eu no more than {@link #availableEU} */
    void draw(long eu) {
        int liters = (int) eu * LITERS_PER_EU;
        steam -= liters;
        vented += liters;
    }

    boolean isHissDue() {
        return vented >= litersPerHiss.getAsInt();
    }

    /** What was used beyond that already counts towards the next hiss. */
    void hiss() {
        vented %= litersPerHiss.getAsInt();
    }

    /** If the tank was made smaller in the config, the rest is lost. */
    void readFromNBT(NBTTagCompound nbt) {
        steam = Math.max(0, Math.min(nbt.getInteger(NBT_STEAM), capacity()));
        vented = nbt.getInteger(NBT_VENTED);
    }

    void writeToNBT(NBTTagCompound nbt) {
        nbt.setInteger(NBT_STEAM, steam);
        nbt.setInteger(NBT_VENTED, vented);
    }
}
