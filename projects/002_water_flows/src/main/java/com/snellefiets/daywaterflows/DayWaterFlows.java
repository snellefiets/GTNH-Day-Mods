package com.snellefiets.daywaterflows;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

/**
 * Entry point of the mod. It only passes things on, what happens in which loading phase is in the proxies.
 * <p>
 * "required-after" means: without that mod the game does not start, and it is fully loaded before this one.
 */
@Mod(
    modid = DayWaterFlows.MOD_ID,
    name = DayWaterFlows.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    guiFactory = "com.snellefiets.daywaterflows.client.ConfigScreenFactory",
    dependencies = "required-after:daylib@[0.16.0,);" + "required-after:gtnhlib;"
        + "required-after:gregtech;"
        + "after:Waila;")
public class DayWaterFlows {

    /** Sits in every saved world. Never change it again after the first time playing. */
    public static final String MOD_ID = "daywaterflows";
    public static final String MOD_NAME = "Day Water Flows";
    /** The names of the config entries in en_US.lang. Without this the menu shows their keys. */
    public static final String MENU_NAMES = "config.%mod.%cat.%field";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @SidedProxy(
        clientSide = "com.snellefiets.daywaterflows.ClientProxy",
        serverSide = "com.snellefiets.daywaterflows.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        proxy.loadComplete(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }
}
