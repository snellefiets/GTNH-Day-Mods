package com.snellefiets.dayioplug;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;

/**
 * Entry point of the mod. It only passes on, what happens in which loading phase is in the proxies.
 * <p>
 * "required-after" means: without this mod the game does not start, and it has finished loading before. "after" only
 * loads later if the mod is there.
 */
@Mod(
    modid = DayIoPlug.MOD_ID,
    name = DayIoPlug.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:daylib@[0.6.0,);" + "required-after:gregtech;"
        + "required-after:modularui2;"
        + "required-after:gtnhlib;"
        + "after:Waila;"
        + "after:BuildCraft|Transport;"
        + "after:endercore;"
        + "after:dreamcraft;")
public class DayIoPlug {

    /** Is in every saved world. Never change it again once a world has been played. */
    public static final String MOD_ID = "dayioplug";
    public static final String MOD_NAME = "Day IO Plug";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @SidedProxy(
        clientSide = "com.snellefiets.dayioplug.ClientProxy",
        serverSide = "com.snellefiets.dayioplug.CommonProxy")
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
    public void serverStopped(FMLServerStoppedEvent event) {
        proxy.serverStopped(event);
    }
}
