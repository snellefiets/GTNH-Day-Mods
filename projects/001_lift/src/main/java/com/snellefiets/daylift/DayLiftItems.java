package com.snellefiets.daylift;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.snellefiets.daylift.platform.ItemPlatform;

import cpw.mods.fml.common.registry.GameRegistry;

/** All items of the lift that are not blocks. */
public final class DayLiftItems {

    public static final String PLATFORM = "plattform";

    public static Item platform;

    private DayLiftItems() {}

    static void register() {
        platform = new ItemPlatform().setUnlocalizedName(DayLift.MOD_ID + "." + PLATFORM)
            .setTextureName(DayLift.MOD_ID + ":" + PLATFORM)
            .setCreativeTab(CreativeTabs.tabTransport)
            .setMaxStackSize(1);
        GameRegistry.registerItem(platform, PLATFORM);
    }
}
