package com.snellefiets.daylightball;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Runs on client and server. */
public class CommonProxy {

    /** Registers item and entity. */
    public void preInit(FMLPreInitializationEvent event) {
        DayLightBall.LOG.info("{} {}", DayLightBall.MOD_NAME, Tags.VERSION);
        DayLightBallItems.register();
        DayLightBallEntities.register();
    }

    /** Only the client has something to do here. */
    public void init(FMLInitializationEvent event) {}

    /** Recipes. Only now are the items and materials of all other mods known. */
    public void postInit(FMLPostInitializationEvent event) {
        DayLightBallRecipes.register();
    }
}
