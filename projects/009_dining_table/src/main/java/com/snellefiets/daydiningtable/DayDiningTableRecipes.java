package com.snellefiets.daydiningtable;

import net.minecraft.init.Blocks;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cpw.mods.fml.common.registry.GameRegistry;

/** The recipe looks like the table: the tabletop above, the legs below and the chest between them. */
final class DayDiningTableRecipes {

    private DayDiningTableRecipes() {}

    static void register() {
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                DayDiningTableBlocks.diningTable,
                "PPP",
                "BTB",
                "B B",
                'P',
                "slabWood",
                'B',
                "stickWood",
                'T',
                Blocks.chest));
    }
}
