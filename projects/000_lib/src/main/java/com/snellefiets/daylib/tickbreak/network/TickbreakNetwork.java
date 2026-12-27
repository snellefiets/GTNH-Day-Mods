package com.snellefiets.daylib.tickbreak.network;

import com.snellefiets.daylib.DayLib;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/** The channel of the library. */
public final class TickbreakNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(DayLib.MOD_ID);

    private TickbreakNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(CountdownMessage.Handler.class, CountdownMessage.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(HoldMessage.Handler.class, HoldMessage.class, 1, Side.CLIENT);
        CHANNEL.registerMessage(AliveMessage.Handler.class, AliveMessage.class, 2, Side.SERVER);
    }

    /** To everybody on the server. */
    public static void sendCountdown(int ticksLeft) {
        CHANNEL.sendToAll(new CountdownMessage(ticksLeft));
    }
}
