package com.snellefiets.dayblocklabels;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Entry point of the mod. It only passes things on, the proxies show what happens in which loading phase.
 * <p>
 * Iron Chests, NEI and HoloInventory are not required. If they are there, they load first.
 */
@Mod(
    modid = DayBlockLabels.MOD_ID,
    name = DayBlockLabels.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "after:IronChest;" + "after:NotEnoughItems;" + "after:holoinventory;")
public class DayBlockLabels {

    /** Is stored in every saved world. Never change it after the first time it was played. */
    public static final String MOD_ID = "dayblocklabels";
    public static final String MOD_NAME = "Day Block Labels";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @Mod.Instance(DayBlockLabels.MOD_ID)
    public static DayBlockLabels instance;

    @SidedProxy(
        clientSide = "com.snellefiets.dayblocklabels.ClientProxy",
        serverSide = "com.snellefiets.dayblocklabels.CommonProxy")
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
