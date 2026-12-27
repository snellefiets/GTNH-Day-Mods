package com.snellefiets.dayoutfitchest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Entry point of the mod. It only delegates: the proxies define what happens in which load phase. The mods behind
 * "after" give the player more slots, the chest works without them too.
 */
@Mod(
    modid = DayOutfitChest.MOD_ID,
    name = DayOutfitChest.MOD_NAME,
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:gtnhlib;" + "required-after:IronChest;"
        + "required-after:gregtech;"
        + "after:TConstruct;"
        + "after:Baubles;"
        + "after:adventurebackpack;"
        + "after:Backpack;"
        + "after:GalacticraftCore;"
        + "after:cosmeticarmorreworked;"
        + "after:aether_legacy;")
public class DayOutfitChest {

    /** Stored in every saved world. Never change it once the mod has been played with. */
    public static final String MOD_ID = "dayoutfitchest";
    public static final String MOD_NAME = "Day Outfit Chest";
    public static final Logger LOG = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static DayOutfitChest instance;

    @SidedProxy(
        clientSide = "com.snellefiets.dayoutfitchest.ClientProxy",
        serverSide = "com.snellefiets.dayoutfitchest.CommonProxy")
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
