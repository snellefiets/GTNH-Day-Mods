package com.snellefiets.dayioplug;

import net.minecraft.item.ItemStack;

import com.snellefiets.daylib.DayLibBlocks;

import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.objects.ItemData;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTModHandler.RecipeBits;
import gregtech.api.util.GTOreDictUnificator;

/** All recipes of the mod. Letters in the pattern: d = screwdriver, h = hammer. */
final class DayIoPlugRecipes {

    private DayIoPlugRecipes() {}

    static void register() {
        ItemStack ironHull = new ItemStack(DayLibBlocks.ironHull);
        // BITS: the same switches as in the recipes of GregTech
        GTModHandler
            .addCraftingRecipe(ironHull, RecipeBits.BITS, new Object[] { "PPP", "PhP", "PPP", 'P', "plateAnyIron" });

        ItemStack plug = new ItemStack(DayIoPlugBlocks.ioplug);
        // Without REVERSIBLE: what it is worth when taken apart is given below
        GTModHandler.addCraftingRecipe(
            plug,
            RecipeBits.NOT_REMOVABLE | RecipeBits.BUFFERED,
            new Object[] { "SdS", "TKP", 'S', "screwAnyIron", 'T', "stickAnyIron", 'K', ironHull, 'P',
                "plateAnyIron" });
        long iron = 9 * OrePrefixes.plate.getMaterialAmount() + 2 * OrePrefixes.screw.getMaterialAmount()
            + OrePrefixes.stick.getMaterialAmount();
        GTOreDictUnificator.addItemData(plug, new ItemData(Materials.Iron, iron));
    }
}
