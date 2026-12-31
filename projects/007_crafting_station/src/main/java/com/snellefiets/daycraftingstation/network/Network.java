package com.snellefiets.daycraftingstation.network;

import com.snellefiets.daycraftingstation.DayCraftingStation;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/** The network channel of the mod. */
public final class Network {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE
        .newSimpleChannel(DayCraftingStation.MOD_ID);

    private Network() {}

    public static void register() {
        CHANNEL.registerMessage(StationOpened.Handler.class, StationOpened.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(BulkContents.Handler.class, BulkContents.class, 1, Side.CLIENT);
    }
}
