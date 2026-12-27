package com.snellefiets.daylift.platform;

import java.lang.reflect.Field;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;

import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * For this many ticks a player has been in the air. Servers that do not allow flying kick them after 80, and Minecraft
 * only counts blocks as ground.
 */
final class SolidGround {

    private static final Field FLOATING_TICKS = ReflectionHelper
        .findField(NetHandlerPlayServer.class, "floatingTickCount", "field_147365_f");

    private SolidGround() {}

    /** Every tick for everyone who stands on something that is not a block. */
    static void isUnder(EntityPlayerMP player) {
        try {
            FLOATING_TICKS.setInt(player.playerNetServerHandler, 0);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
