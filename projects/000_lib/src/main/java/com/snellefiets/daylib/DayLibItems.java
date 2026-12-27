package com.snellefiets.daylib;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import cpw.mods.fml.common.registry.GameRegistry;

/** Plain items shared by several mods. Their recipes are registered by the mod that needs them. */
public final class DayLibItems {

    public static final String BRONZE_BUTTON = "bronzeknopf";

    public static Item bronzeButton;

    private DayLibItems() {}

    static void register() {
        bronzeButton = new Item().setUnlocalizedName(DayLib.MOD_ID + "." + BRONZE_BUTTON)
            .setTextureName(DayLib.MOD_ID + ":" + BRONZE_BUTTON)
            .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(bronzeButton, BRONZE_BUTTON);
    }
}
