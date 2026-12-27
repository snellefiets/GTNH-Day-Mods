package com.snellefiets.dayioplug;

import com.snellefiets.dayioplug.device.SlotChecker;
import com.snellefiets.dayioplug.pipe.EnderConnection;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;

/** Runs on client and server. */
public class CommonProxy {

    /** Read the config, then register blocks, items and tile entities. */
    public void preInit(FMLPreInitializationEvent event) {
        DayIoPlug.LOG.info("{} {}", DayIoPlug.MOD_NAME, Tags.VERSION);
        DayIoPlugConfig.register();
        DayIoPlugBlocks.register();
    }

    /** Register event handlers. From here on the items of the other mods are known. */
    public void init(FMLInitializationEvent event) {
        FMLCommonHandler.instance()
            .bus()
            .register(new SlotChecker());
        if (Loader.isModLoaded("Waila")) {
            FMLInterModComms.sendMessage("Waila", "register", "com.snellefiets.dayioplug.waila.PlugWaila.register");
        }
        if (Loader.isModLoaded("endercore")) EnderConnection.register();
    }

    /** Recipes. From here on the items and materials of the other mods are known. */
    public void postInit(FMLPostInitializationEvent event) {
        DayIoPlugRecipes.register();
    }

    /** Only for what has to run after all other mods. */
    public void loadComplete(FMLLoadCompleteEvent event) {}

    /** Nothing from this world may get into the next one. */
    public void serverStopped(FMLServerStoppedEvent event) {
        SlotChecker.clear();
    }
}
