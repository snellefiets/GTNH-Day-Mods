package com.snellefiets.daytoolstation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;

/**
 * Entry point of the mod. It only passes on, the proxies say what happens in which loading phase.
 * <p>
 * "required-after" means: the game does not start without that mod, and it is loaded first. "after" only loads later if
 * it is present.
 */
@Mod(
    modid = DayToolStation.MOD_ID,
    name = DayToolStation.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:TConstruct;" + "after:NotEnoughItems;")
public class DayToolStation {

    /** Part of every saved world. Never change it once a world has been played. */
    public static final String MOD_ID = "daytoolstation";
    public static final String MOD_NAME = "Day Tool Station";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @SidedProxy(
        clientSide = "com.snellefiets.daytoolstation.ClientProxy",
        serverSide = "com.snellefiets.daytoolstation.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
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
