package com.snellefiets.daylightball;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import cpw.mods.fml.common.registry.GameRegistry;

/** All items of the mod. The name is final once a world has been played. */
public final class DayLightBallItems {

    public static final String LIGHT_BALL = "light_ball";

    public static Item lightBall;

    private DayLightBallItems() {}

    static void register() {
        lightBall = new ItemLightBall().setUnlocalizedName(DayLightBall.MOD_ID + "." + LIGHT_BALL)
            .setTextureName(DayLightBall.MOD_ID + ":" + LIGHT_BALL)
            .setCreativeTab(CreativeTabs.tabTools)
            .setMaxStackSize(16);
        GameRegistry.registerItem(lightBall, LIGHT_BALL);
    }
}
