package com.snellefiets.daylift.network;

import com.snellefiets.daylift.DayLift;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/** The network channel of the lift. The numbers of the packets have to be the same on client and server. */
public final class LiftNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(DayLift.MOD_ID);

    private LiftNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(ControlPacket.Handler.class, ControlPacket.class, 0, Side.SERVER);
        CHANNEL.registerMessage(RidePacket.Handler.class, RidePacket.class, 1, Side.CLIENT);
    }
}
