package com.snellefiets.dayoutfitchest;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cpw.mods.fml.common.registry.GameRegistry;

/** The recipe looks like the block: the Iron Chest on a rod with a foot, and the tools for it. */
final class DayOutfitChestRecipes {

    private DayOutfitChestRecipes() {}

    static void register() {
        // Metadata 0 is the iron one, the others are copper, gold and so on
        ItemStack ironChest = GameRegistry.findItemStack("IronChest", "BlockIronChest", 1);
        if (ironChest == null) {
            DayOutfitChest.LOG.error("There is no Iron Chest, so the Outfit Chest has no recipe");
            return;
        }
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                DayOutfitChestBlocks.outfitChest,
                "SCH",
                " R ",
                " P ",
                'S',
                "craftingToolScrewdriver",
                'H',
                "craftingToolHardHammer",
                'C',
                ironChest,
                'R',
                "stickIron",
                'P',
                "plateIron"));
    }
}
