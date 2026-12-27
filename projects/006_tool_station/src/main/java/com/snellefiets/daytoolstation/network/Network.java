package com.snellefiets.daytoolstation.network;

import com.snellefiets.daytoolstation.DayToolStation;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/** The network channel of the mod. */
public final class Network {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(DayToolStation.MOD_ID);

    /** Client and server have to use the same one. */
    private static final int CHOICE_NUMBER = 0;

    private Network() {}

    public static void register() {
        CHANNEL.registerMessage(ChoiceMessage.Handler.class, ChoiceMessage.class, CHOICE_NUMBER, Side.SERVER);
    }
}
