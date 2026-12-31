package com.snellefiets.daycreatures;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Entry point of the mod. It only delegates: the proxies define what happens in which load phase. */
@Mod(
    modid = DayCreatures.MOD_ID,
    name = DayCreatures.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    guiFactory = "com.snellefiets.daycreatures.client.SettingsFactory",
    dependencies = "required-after:daylib@[0.19.0,);required-after:gtnhlib;after:gregtech;after:dayweather;")
public class DayCreatures {

    /** Stored in every saved world. Never change it once the mod has been played with. */
    public static final String MOD_ID = "daycreatures";
    public static final String MOD_NAME = "Day Creatures";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static DayCreatures instance;

    @SidedProxy(
        clientSide = "com.snellefiets.daycreatures.ClientProxy",
        serverSide = "com.snellefiets.daycreatures.CommonProxy")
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
