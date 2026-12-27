package com.snellefiets.daydiningtable;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Entry point of the mod. It only passes on, the proxies say what happens in which loading phase. */
@Mod(
    modid = DayDiningTable.MOD_ID,
    name = DayDiningTable.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:AppleCore;" + "required-after:gtnhlib;" + "after:SpiceOfLife;")
public class DayDiningTable {

    /** Part of every saved world. Never change it once a world has been played. */
    public static final String MOD_ID = "daydiningtable";
    public static final String MOD_NAME = "Day Dining Table";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static DayDiningTable instance;

    @SidedProxy(
        clientSide = "com.snellefiets.daydiningtable.ClientProxy",
        serverSide = "com.snellefiets.daydiningtable.CommonProxy")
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
