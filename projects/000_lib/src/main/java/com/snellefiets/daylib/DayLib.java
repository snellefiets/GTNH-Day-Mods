package com.snellefiets.daylib;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;

/**
 * Entry point of the mod. It only passes on, the proxies say what happens in which loading phase.
 * <p>
 * "required-after" means: the game does not start without that mod, and it is loaded first.
 * <p>
 * Day Fuels is not needed. But up to 0.1.2 it brings its own creosote coal, and a world with both of them could not be
 * loaded anymore after the next update.
 */
@Mod(
    modid = DayLib.MOD_ID,
    name = DayLib.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    guiFactory = "com.snellefiets.daylib.client.SettingsFactory",
    dependencies = "required-after:gregtech;" + "required-after:gtnhlib;"
        + "required-after:structurelib;"
        + "required-after:modularui2;"
        + "after:Waila;"
        + "after:dreamcraft;"
        + "after:InGameInfoXML;"
        + "before:dayfuels@[0.2.0,);")
public class DayLib {

    /** Part of every saved world. Never change it once a world has been played. */
    public static final String MOD_ID = "daylib";
    public static final String MOD_NAME = "Day Lib";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @SidedProxy(clientSide = "com.snellefiets.daylib.ClientProxy", serverSide = "com.snellefiets.daylib.CommonProxy")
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

    @Mod.EventHandler
    public void serverStopping(FMLServerStoppingEvent event) {
        proxy.serverStopping(event);
    }
}
