package com.snellefiets.daycraftingstation;

import net.minecraftforge.common.MinecraftForge;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.snellefiets.daycraftingstation.network.BulkContents;
import com.snellefiets.daycraftingstation.network.Network;
import com.snellefiets.daycraftingstation.network.StationOpened;
import com.snellefiets.daycraftingstation.station.SingleDrops;
import com.snellefiets.daycraftingstation.station.StationGuiHandler;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import tconstruct.common.TProxyCommon;

/** Runs on client and server. */
public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        DayCraftingStation.LOG.info("{} {}", DayCraftingStation.MOD_NAME, Tags.VERSION);
        try {
            DayCraftingStationConfig.register();
        } catch (ConfigException error) {
            throw new IllegalStateException(error);
        }
        Network.register();
    }

    /** Tinkers also registers its windows in init. The later entry counts. */
    public void init(FMLInitializationEvent event) {
        TProxyCommon.registerServerGuiHandler(StationGuiHandler.CRAFTING_STATION, new StationGuiHandler());
        MinecraftForge.EVENT_BUS.register(new SingleDrops());
    }

    /** Only on the client. */
    public void receive(StationOpened message) {}

    /** Only on the client. */
    public void receive(BulkContents message) {}
}
