package com.snellefiets.daywaterflows;

import net.minecraftforge.common.MinecraftForge;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.snellefiets.daylib.api.WorldLiquid;
import com.snellefiets.daywaterflows.bucket.BucketDispenser;
import com.snellefiets.daywaterflows.bucket.ForeignBuckets;
import com.snellefiets.daywaterflows.command.WaterCommand;
import com.snellefiets.daywaterflows.compat.BubbleColumns;
import com.snellefiets.daywaterflows.compat.DrillCarts;
import com.snellefiets.daywaterflows.compat.TunnelBores;
import com.snellefiets.daywaterflows.config.ControlTickerConfig;
import com.snellefiets.daywaterflows.config.DisplacementConfig;
import com.snellefiets.daywaterflows.config.FlowConfig;
import com.snellefiets.daywaterflows.config.GapsConfig;
import com.snellefiets.daywaterflows.config.LiquidsConfig;
import com.snellefiets.daywaterflows.config.MessengerConfig;
import com.snellefiets.daywaterflows.config.PerformanceConfig;
import com.snellefiets.daywaterflows.config.PipeConfig;
import com.snellefiets.daywaterflows.config.PumpConfig;
import com.snellefiets.daywaterflows.config.SealingConfig;
import com.snellefiets.daywaterflows.config.SwitchConfig;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.gaps.LeakyBlocks;
import com.snellefiets.daywaterflows.overworld.LibConnector;
import com.snellefiets.daywaterflows.overworld.OverworldEvents;
import com.snellefiets.daywaterflows.pump.PumpEvents;
import com.snellefiets.daywaterflows.pump.PumpFeeder;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

/** Runs on client and server. */
public class CommonProxy {

    /** Read the config, register blocks and items. */
    public void preInit(FMLPreInitializationEvent event) {
        DayWaterFlows.LOG.info("{} {}", DayWaterFlows.MOD_NAME, Tags.VERSION);
        ConfigurationManager.registerConfig(LiquidsConfig.class);
        ConfigurationManager.registerConfig(FlowConfig.class);
        ConfigurationManager.registerConfig(SealingConfig.class);
        ConfigurationManager.registerConfig(ControlTickerConfig.class);
        ConfigurationManager.registerConfig(MessengerConfig.class);
        ConfigurationManager.registerConfig(PerformanceConfig.class);
        ConfigurationManager.registerConfig(SwitchConfig.class);
        ConfigurationManager.registerConfig(DisplacementConfig.class);
        ConfigurationManager.registerConfig(PumpConfig.class);
        ConfigurationManager.registerConfig(PipeConfig.class);
        ConfigurationManager.registerConfig(GapsConfig.class);
        DayWaterFlowsBlocks.register();
        DayWaterFlowsItems.register();
    }

    /** Register event handlers, tell WAILA. */
    public void init(FMLInitializationEvent event) {
        registerOnBothBuses(new OverworldEvents());
        registerOnBothBuses(new PumpEvents());
        registerOnBothBuses(new TunnelBores());
        MinecraftForge.EVENT_BUS.register(new ForeignBuckets());
        MinecraftForge.EVENT_BUS.register(new DrillCarts());
        if (Loader.isModLoaded("Waila")) {
            FMLInterModComms
                .sendMessage("Waila", "register", "com.snellefiets.daywaterflows.waila.PipeEndWaila.register");
        }
    }

    /** Ticks come over the one of FML, everything else over that of Forge. */
    protected static void registerOnBothBuses(Object events) {
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance()
            .bus()
            .register(events);
    }

    /** Recipes. */
    public void postInit(FMLPostInitializationEvent event) {
        DayWaterFlowsRecipes.register();
    }

    /** Only now all blocks are final. The Lib had its turn already, it is loaded before this mod. */
    public void loadComplete(FMLLoadCompleteEvent event) {
        FlowingLiquids.setUp();
        LeakyBlocks.setUp();
        WorldLiquid.register(DayWaterFlows.MOD_ID, new LibConnector());
        BucketDispenser.register();
        PumpFeeder.checkNames();
        BubbleColumns.setUp();
    }

    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new WaterCommand());
    }

    /** Is the client in a dimension right now where something flows? Only asked while drawing. */
    public boolean isClientWhereItFlows() {
        return false;
    }
}
