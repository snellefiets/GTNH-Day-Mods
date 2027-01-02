package com.snellefiets.dayblocklabels;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import cpw.mods.fml.common.registry.GameRegistry;

/** All recipes of the mod. */
final class DayBlockLabelsRecipes {

    private DayBlockLabelsRecipes() {}

    /** Shapeless, so it also fits into the small grid in the inventory. */
    static void register() {
        GameRegistry.addRecipe(
            new ShapelessOreRecipe(
                new ItemStack(DayBlockLabelsBlocks.blockLabel, 8),
                Items.paper,
                "stickWood",
                "stickWood"));
    }
}
