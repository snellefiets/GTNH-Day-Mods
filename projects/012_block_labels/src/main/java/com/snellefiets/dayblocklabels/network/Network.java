package com.snellefiets.dayblocklabels.network;

import com.snellefiets.dayblocklabels.DayBlockLabels;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/**
 * The mod's own channel from the player to the server. For the buttons the message Minecraft already has for that is
 * enough.
 */
public final class Network {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(DayBlockLabels.MOD_ID);

    private Network() {}

    public static void register() {
        CHANNEL.registerMessage(ItemChoiceMessage.Handler.class, ItemChoiceMessage.class, 0, Side.SERVER);
        CHANNEL.registerMessage(InscriptionMessage.Handler.class, InscriptionMessage.class, 1, Side.SERVER);
        CHANNEL.registerMessage(CtrlClickMessage.Handler.class, CtrlClickMessage.class, 2, Side.SERVER);
    }
}
