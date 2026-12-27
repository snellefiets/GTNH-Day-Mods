package com.snellefiets.daydiningtable.network;

import com.snellefiets.daydiningtable.DayDiningTable;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/**
 * Our own channel from the server to the player. For the buttons, the message Minecraft already has for them is enough.
 */
public final class Network {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(DayDiningTable.MOD_ID);

    private Network() {}

    public static void register() {
        CHANNEL.registerMessage(MealStatus.Handler.class, MealStatus.class, 0, Side.CLIENT);
    }
}
