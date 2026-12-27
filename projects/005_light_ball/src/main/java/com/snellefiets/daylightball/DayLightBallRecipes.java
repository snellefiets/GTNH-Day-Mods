package com.snellefiets.daylightball;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTModHandler.RecipeBits;

/** The recipe of the light ball. The arrangement does not matter, four slots are enough. */
final class DayLightBallRecipes {

    private DayLightBallRecipes() {}

    static void register() {
        GTModHandler.addShapelessCraftingRecipe(
            new ItemStack(DayLightBallItems.lightBall),
            RecipeBits.NOT_REMOVABLE | RecipeBits.BUFFERED,
            new Object[] { "blockGlass", "slimeball", "dustTricalciumPhosphate",
                new ItemStack(Blocks.redstone_torch) });
    }
}
