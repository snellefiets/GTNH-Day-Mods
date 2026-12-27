package com.snellefiets.daylift;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Entry point of the mod. Only passes on, the proxies say what happens in which loading phase.
 * <p>
 * "required-after" means: without this mod the game does not start, and it is loaded completely before this one.
 * "after" only applies if it is there.
 */
@Mod(
    modid = DayLift.MOD_ID,
    name = DayLift.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:daylib@[0.12.0,);" + "required-after:gregtech;"
        + "required-after:gtnhlib;"
        + "required-after:postea;"
        + "required-after:structurelib;"
        + "after:Railcraft;"
        + "after:Waila;"
        + "after:dreamcraft;")
public class DayLift {

    /** Part of every saved world. Never change it after the first time playing. */
    public static final String MOD_ID = "daylift";
    public static final String MOD_NAME = "Day Lift";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static DayLift instance;

    @SidedProxy(clientSide = "com.snellefiets.daylift.ClientProxy", serverSide = "com.snellefiets.daylift.CommonProxy")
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
