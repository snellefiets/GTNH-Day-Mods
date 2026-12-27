package com.snellefiets.daylib;

import net.minecraft.item.ItemStack;

import gregtech.api.enums.ItemList;
import gregtech.api.util.GTModHandler;

/** Recipes of the library. Only for blocks that several mods need, everything else is in its own mod. */
final class DayLibRecipes {

    private DayLibRecipes() {}

    static void register() {
        // d = screwdriver, h = hammer. BITS: the same flags as the recipes of GregTech
        GTModHandler.addCraftingRecipe(
            new ItemStack(DayLibBlocks.steamPowerUnit),
            GTModHandler.RecipeBits.BITS,
            new Object[] { "SdS", "ZGZ", " h ", 'S', "screwAnyIron", 'Z', "gearGtSmallAnyIron", 'G',
                ItemList.Hull_Bronze_Bricks });
    }
}
