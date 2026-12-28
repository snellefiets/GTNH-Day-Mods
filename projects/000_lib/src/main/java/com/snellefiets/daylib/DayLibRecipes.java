package com.snellefiets.daylib;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

import com.snellefiets.daylib.glass.Inspectors;

import gregtech.api.enums.ItemList;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTModHandler;

/** Recipes of the library. Only for blocks that several mods need, everything else is in its own mod. */
final class DayLibRecipes {

    private DayLibRecipes() {}

    static void register() {
        // d = screwdriver, h = hammer, x = wire cutter. BITS: the same flags as the recipes of GregTech
        GTModHandler.addCraftingRecipe(
            new ItemStack(DayLibBlocks.steamPowerUnit),
            GTModHandler.RecipeBits.BITS,
            new Object[] { "SdS", "ZGZ", " h ", 'S', "screwAnyIron", 'Z', "gearGtSmallAnyIron", 'G',
                ItemList.Hull_Bronze_Bricks });
        if (!Inspectors.registered()
            .isEmpty()) registerInspectionGlass();
        showCreosoteCoalInBoilerPage();
    }

    /** For NEI only. The large boilers themselves ask for the burn time, but their page has a fixed list. */
    private static void showCreosoteCoalInBoilerPage() {
        RecipeMaps.largeBoilerFakeFuels.getBackend()
            .addSolidRecipe(new ItemStack(DayLibItems.creosoteCoal));
    }

    /** Without a mod that explains something, it would be a tool without any use. */
    private static void registerInspectionGlass() {
        DayLibItems.inspectionGlass.setCreativeTab(CreativeTabs.tabTools);
        GTModHandler.addCraftingRecipe(
            new ItemStack(DayLibItems.inspectionGlass),
            GTModHandler.RecipeBits.BITS,
            new Object[] { "III", "IGI", "dSx", 'I', "stickAnyIron", 'G', "blockGlass", 'S', "stickGold" });
    }
}
