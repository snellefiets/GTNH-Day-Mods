package com.snellefiets.daylib.tickday.network;

import com.snellefiets.daylib.DayLib;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/** The channel of the library. */
public final class TickDayNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(DayLib.MOD_ID);

    private TickDayNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(CountdownMessage.Handler.class, CountdownMessage.class, 0, Side.CLIENT);
    }

    /** To everybody on the server. */
    public static void sendCountdown(int ticksLeft) {
        CHANNEL.sendToAll(new CountdownMessage(ticksLeft));
    }
}
