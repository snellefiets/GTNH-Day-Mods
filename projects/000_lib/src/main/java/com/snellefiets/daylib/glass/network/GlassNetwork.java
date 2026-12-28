package com.snellefiets.daylib.glass.network;

import com.snellefiets.daylib.DayLib;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/** The channel of the Inspection Glass. */
public final class GlassNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE
        .newSimpleChannel(DayLib.MOD_ID + "_glass");

    private GlassNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(GlassRequest.Handler.class, GlassRequest.class, 0, Side.SERVER);
        CHANNEL.registerMessage(GlassReply.Handler.class, GlassReply.class, 1, Side.CLIENT);
    }
}
