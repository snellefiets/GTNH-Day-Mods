package com.snellefiets.daylib;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.snellefiets.daylib.api.ItemWithTooltip;
import com.snellefiets.daylib.fuel.CreosoteCoal;
import com.snellefiets.daylib.glass.ItemInspectionGlass;

import cpw.mods.fml.common.registry.GameRegistry;

/** Plain items shared by several mods. Their recipes are registered by the mod that needs them. */
public final class DayLibItems {

    public static final String BRONZE_BUTTON = "bronzeknopf";
    public static final String DOMPOST = "dompost";

    public static Item bronzeButton;
    public static Item inspectionGlass;
    /** Burns wherever coal burns. Only made with Day Fuels. */
    public static Item creosoteCoal;
    /** Compost, shared by the mods that make it and the ones that use it. */
    public static Item dompost;

    private DayLibItems() {}

    static void register() {
        bronzeButton = new Item().setUnlocalizedName(DayLib.MOD_ID + "." + BRONZE_BUTTON)
            .setTextureName(DayLib.MOD_ID + ":" + BRONZE_BUTTON)
            .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(bronzeButton, BRONZE_BUTTON);
        inspectionGlass = new ItemInspectionGlass();
        GameRegistry.registerItem(inspectionGlass, ItemInspectionGlass.NAME);
        creosoteCoal = new ItemWithTooltip(DayLib.MOD_ID, CreosoteCoal.NAME, 2);
        GameRegistry.registerItem(creosoteCoal, CreosoteCoal.NAME);
        dompost = new ItemWithTooltip(DayLib.MOD_ID, DOMPOST, 1);
        GameRegistry.registerItem(dompost, DOMPOST);
    }
}
