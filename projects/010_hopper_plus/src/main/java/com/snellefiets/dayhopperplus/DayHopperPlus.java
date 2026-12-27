package com.snellefiets.dayhopperplus;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Entry point of the mod. It only passes on, the proxies say what happens in which loading phase.
 * <p>
 * "required-after" means: the game does not start without that mod, and it is loaded first.
 */
@Mod(
    modid = DayHopperPlus.MOD_ID,
    name = DayHopperPlus.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    guiFactory = "com.snellefiets.dayhopperplus.client.SettingsFactory",
    dependencies = "required-after:gregtech;" + "required-after:gtnhlib;" + "after:dreamcraft;")
public class DayHopperPlus {

    /** Part of every saved world. Never change it once a world has been played. */
    public static final String MOD_ID = "dayhopperplus";
    /** Up to 0.1.0 it was called Hopper Plus. Everything internal keeps that name, it is part of the save. */
    public static final String MOD_NAME = "Day Hoppy";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static DayHopperPlus instance;

    @SidedProxy(
        clientSide = "com.snellefiets.dayhopperplus.ClientProxy",
        serverSide = "com.snellefiets.dayhopperplus.CommonProxy")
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
}
