package com.snellefiets.daycreatures.squirrel;

import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.server.MinecraftServer;

/** The leaves and the grass move where a squirrel leaps or digs. Sent only to those close by. */
final class Rustling {

    /** In blocks. */
    private static final double RANGE = 8;
    private static final String SOUND = "step.grass";
    private static final float VOLUME = 0.25F;
    private static final float LOWEST = 1.2F;
    private static final float HIGHER = 0.3F;

    private Rustling() {}

    static void around(EntitySquirrel animal) {
        double x = animal.posX;
        double y = animal.posY;
        double z = animal.posZ;
        float pitch = LOWEST + animal.getRNG()
            .nextFloat() * HIGHER;
        MinecraftServer.getServer()
            .getConfigurationManager()
            .sendToAllNear(x, y, z, RANGE, animal.dimension, new S29PacketSoundEffect(SOUND, x, y, z, VOLUME, pitch));
    }
}
