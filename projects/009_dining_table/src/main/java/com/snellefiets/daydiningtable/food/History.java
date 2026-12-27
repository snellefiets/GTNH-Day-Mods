package com.snellefiets.daydiningtable.food;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.Loader;

/** What did this player eat last? Without Spice of Life nobody knows, then all food looks the same. */
class History {

    private static final boolean SPICE_OF_LIFE = Loader.isModLoaded("SpiceOfLife");

    static History of(EntityPlayer player) {
        return SPICE_OF_LIFE ? new SpiceHistory(player) : new History();
    }

    /** Lunch Box and Lunch Bag: AppleCore takes them for food, but they only contain some. */
    static boolean isContainer(ItemStack stack) {
        return SPICE_OF_LIFE && SpiceHistory.isContainer(stack);
    }

    Familiarity familiarity(ItemStack food) {
        return Familiarity.UNKNOWN;
    }
}
