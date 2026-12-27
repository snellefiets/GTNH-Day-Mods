package com.snellefiets.daylightball;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Entry point of the mod. It only passes on, the proxies say what happens in which loading phase.
 * <p>
 * GregTech provides the dust for the recipe. Angelica makes the light and may be missing, for example on a server.
 */
@Mod(
    modid = DayLightBall.MOD_ID,
    name = DayLightBall.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:gregtech;" + "after:dreamcraft;" + "after:angelica;")
public class DayLightBall {

    /** Part of every saved world. Never change it once a world has been played. */
    public static final String MOD_ID = "daylightball";
    public static final String MOD_NAME = "Day Light Ball";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static DayLightBall instance;

    @SidedProxy(
        clientSide = "com.snellefiets.daylightball.ClientProxy",
        serverSide = "com.snellefiets.daylightball.CommonProxy")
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
}
