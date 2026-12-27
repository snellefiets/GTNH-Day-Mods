package com.snellefiets.dayhopperplus;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTModHandler.RecipeBits;

/** All recipes of the mod. In GregTech the letter w in the pattern is the wrench, it only wears down. */
final class DayHopperPlusRecipes {

    private DayHopperPlusRecipes() {}

    static void register() {
        convert(Blocks.hopper, DayHopperPlusBlocks.hopperPlus);
    }

    /**
     * The way back. At the end of loading GTNH deletes all recipes for the normal hopper and adds its own, so this one
     * may only come after that.
     */
    static void registerReverse() {
        convert(DayHopperPlusBlocks.hopperPlus, Blocks.hopper);
    }

    /** With the wrench to its right, one becomes the other. */
    private static void convert(Block from, Block to) {
        GTModHandler.addCraftingRecipe(
            new ItemStack(to),
            RecipeBits.NOT_REMOVABLE | RecipeBits.BUFFERED,
            new Object[] { "Hw", 'H', new ItemStack(from) });
    }
}
