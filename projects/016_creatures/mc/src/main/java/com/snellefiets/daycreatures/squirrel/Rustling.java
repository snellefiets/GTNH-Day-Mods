package com.snellefiets.daycreatures.squirrel;

import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

/** The leaves and the grass move where a squirrel leaps or digs. Sent only to those close by. */
final class Rustling {

    /** In blocks. */
    private static final double RANGE = 8;
    private static final SoundEvent SOUND = SoundEvent
        .createVariableRangeEvent(Identifier.withDefaultNamespace("block.grass.step"));
    private static final float VOLUME = 0.25F;
    private static final float LOWEST = 1.2F;
    private static final float HIGHER = 0.3F;

    private Rustling() {}

    static void around(EntitySquirrel animal) {
        ClientboundSoundPacket sound = new ClientboundSoundPacket(
            Holder.direct(SOUND),
            SoundSource.NEUTRAL,
            animal.getX(),
            animal.getY(),
            animal.getZ(),
            VOLUME,
            LOWEST + animal.dice()
                .nextFloat() * HIGHER,
            animal.dice()
                .nextLong());
        for (Player player : animal.level()
            .players()) {
            boolean isClose = player.distanceToSqr(animal) < RANGE * RANGE;
            if (isClose && player instanceof ServerPlayer listener) listener.connection.send(sound);
        }
    }
}
