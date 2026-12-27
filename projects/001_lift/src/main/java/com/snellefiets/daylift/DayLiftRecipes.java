package com.snellefiets.daylift;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.snellefiets.daylib.DayLibItems;

import gregtech.api.util.GTModHandler;

/** All recipes of the lift. Letters in the pattern: d = screwdriver, h = hammer, f = file. */
final class DayLiftRecipes {

    private DayLiftRecipes() {}

    static void register() {
        ItemStack railcraftRail = GTModHandler.getModItem("Railcraft", "part.rail", 1, 0);
        if (railcraftRail == null) {
            DayLift.LOG.warn("No recipes for the rails: Standard Rail from Railcraft is missing");
        } else {
            recipe(
                new ItemStack(DayLiftBlocks.guideRail),
                "SdS",
                " T ",
                " G ",
                'S',
                "screwAnyIron",
                'T',
                new ItemStack(Blocks.stone, 1, 0),
                'G',
                railcraftRail);
        }
        ItemStack button = new ItemStack(DayLibItems.bronzeButton);
        recipe(button, " h ", " P ", " f ", 'P', "plateBronze");
        recipe(
            new ItemStack(DayLiftBlocks.guideRailWithButton),
            "SK",
            'S',
            new ItemStack(DayLiftBlocks.guideRail),
            'K',
            button);
        // The same two rails: side by side the junction, one above the other the outer edge
        recipe(new ItemStack(DayLiftBlocks.junction), "SS", 'S', new ItemStack(DayLiftBlocks.guideRail));
        recipe(new ItemStack(DayLiftBlocks.outerEdge), "S", "S", 'S', new ItemStack(DayLiftBlocks.guideRail));
        recipe(new ItemStack(DayLiftBlocks.innerEdge), "d", "S", 'S', new ItemStack(DayLiftBlocks.guideRail));
        recipe(new ItemStack(DayLiftItems.platform), "SdS", "PPP", 'S', "screwAnyIron", 'P', "plateAnyIron");
    }

    /** BITS: the same switches as for the recipes of GregTech. */
    private static void recipe(ItemStack result, Object... pattern) {
        GTModHandler.addCraftingRecipe(result, GTModHandler.RecipeBits.BITS, pattern);
    }
}
