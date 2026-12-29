package com.snellefiets.daycraftingstation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Entry point of the mod. Only passes things on, what happens in which loading phase is written in the proxies.
 * <p>
 * "required-after" means: without this mod the game does not start, and it always comes first in every phase. That
 * matters here because the last entry wins in the window list of Tinkers.
 */
@Mod(
    modid = DayCraftingStation.MOD_ID,
    name = DayCraftingStation.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:TConstruct;" + "required-after:gtnhlib;" + "after:NotEnoughItems;")
public class DayCraftingStation {

    /** Is part of every saved world. Never change it after the first time playing. */
    public static final String MOD_ID = "daycraftingstation";
    public static final String MOD_NAME = "Day Crafting Station";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @SidedProxy(
        clientSide = "com.snellefiets.daycraftingstation.ClientProxy",
        serverSide = "com.snellefiets.daycraftingstation.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }
}
