package com.snellefiets.daywaterflows;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import gregtech.api.util.GTModHandler;

/** All recipes of the mod, each at the crafting table and without electricity. */
final class DayWaterFlowsRecipes {

    private DayWaterFlowsRecipes() {}

    /** d = screwdriver. */
    static void register() {
        pipeEnd(new ItemStack(DayWaterFlowsBlocks.intake), "rotorBronze");
        pipeEnd(new ItemStack(DayWaterFlowsBlocks.outlet), new ItemStack(Blocks.iron_bars));
        recipe(
            new ItemStack(DayWaterFlowsItems.mopBucket),
            "S",
            "W",
            "B",
            'S',
            "stickWood",
            'W',
            new ItemStack(Blocks.wool, 1, OreDictionary.WILDCARD_VALUE),
            'B',
            new ItemStack(Items.bucket));
    }

    private static void pipeEnd(ItemStack result, Object topItem) {
        recipe(
            result,
            "BOB",
            "CWC",
            "BdB",
            'B',
            "plateBronze",
            'O',
            topItem,
            'C',
            "screwAnyIron",
            'W',
            "pipeSmallWood");
    }

    /** BITS: the same switches as in the recipes of GregTech. */
    private static void recipe(ItemStack result, Object... pattern) {
        GTModHandler.addCraftingRecipe(result, GTModHandler.RecipeBits.BITS, pattern);
    }
}
