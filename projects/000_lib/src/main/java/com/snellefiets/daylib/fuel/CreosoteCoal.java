package com.snellefiets.daylib.fuel;

import net.minecraft.item.ItemStack;

import com.snellefiets.daylib.DayLibItems;

import cpw.mods.fml.common.IFuelHandler;

/** The burn time of creosote coal. Furnaces, boilers and everything else that burns coal ask Forge for it. */
public final class CreosoteCoal implements IFuelHandler {

    /** Part of the save, never change it. */
    public static final String NAME = "creosote_coal";

    public static final int BURN_TICKS = 12_000;

    @Override
    public int getBurnTime(ItemStack fuel) {
        return fuel.getItem() == DayLibItems.creosoteCoal ? BURN_TICKS : 0;
    }
}
