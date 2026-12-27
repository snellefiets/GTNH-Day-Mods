package com.snellefiets.dayoutfitchest.outfit;

import net.minecraft.item.ItemStack;

/** An item in the chest together with the slot of the player it came from. */
public final class StoredItem {

    /** {@link Place#id} */
    public final String place;
    public final int slot;
    public final ItemStack stack;

    StoredItem(String place, int slot, ItemStack stack) {
        this.place = place;
        this.slot = slot;
        this.stack = stack;
    }
}
