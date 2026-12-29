package com.snellefiets.daylib;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.snellefiets.daylib.body.Places;
import com.snellefiets.daylib.door.SpecialDoors;
import com.snellefiets.daylib.fuel.CreosoteCoal;
import com.snellefiets.daylib.glass.network.GlassNetwork;
import com.snellefiets.daylib.glass.network.GlassReply;
import com.snellefiets.daylib.liquid.LiquidBlocks;
import com.snellefiets.daylib.monster.MonsterProtection;
import com.snellefiets.daylib.thread.ServerTasks;
import com.snellefiets.daylib.tickday.TickDayCommand;
import com.snellefiets.daylib.tickday.TickDayConfig;
import com.snellefiets.daylib.tickday.TickDayEvents;
import com.snellefiets.daylib.tickday.network.TickDayNetwork;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Runs on client and server. */
public class CommonProxy {

    private final TickDayEvents tickDay = new TickDayEvents();

    /** Reads the config, then registers blocks, items and tile entities. */
    public void preInit(FMLPreInitializationEvent event) {
        DayLib.LOG.info("{} {}", DayLib.MOD_NAME, Tags.VERSION);
        ConfigurationManager.registerConfig(DayLibConfig.class);
        ConfigurationManager.registerConfig(TickDayConfig.class);
        DayLibBlocks.register();
        DayLibItems.register();
    }

    /** Registers GregTech machines (later is too late), burn times and event handlers. */
    public void init(FMLInitializationEvent event) {
        if (Loader.isModLoaded("Waila")) {
            FMLInterModComms.sendMessage("Waila", "register", "com.snellefiets.daylib.waila.PowerUnitWaila.register");
        }
        GameRegistry.registerFuelHandler(new CreosoteCoal());
        TickDayNetwork.register();
        GlassNetwork.register();
        FMLCommonHandler.instance()
            .bus()
            .register(tickDay);
        FMLCommonHandler.instance()
            .bus()
            .register(new ServerTasks());
        MonsterProtection.register();
    }

    /** Recipes, the slots of a player and special doors. Only now is everything of all other mods known. */
    public void postInit(FMLPostInitializationEvent event) {
        DayLibRecipes.register();
        Places.register();
        SpecialDoors.register();
    }

    /** Only for what has to run after all other mods. */
    public void loadComplete(FMLLoadCompleteEvent event) {
        LiquidBlocks.find();
    }

    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new TickDayCommand());
    }

    /** The world has not been saved yet. */
    public void serverStopping(FMLServerStoppingEvent event) {
        tickDay.serverStopping();
    }

    /** The server says how many ticks are left. Only the client does something with it. */
    public void receiveCountdown(int ticksLeft) {}

    /** The server says what there is to see through the glass. Only the client does something with it. */
    public void receiveInspection(GlassReply message) {}
}
