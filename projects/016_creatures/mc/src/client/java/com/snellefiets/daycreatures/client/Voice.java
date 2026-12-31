package com.snellefiets.daycreatures.client;

import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * A sound that stays with its bird. Minecraft can only make sounds reach further by making them louder, so this one
 * works out by itself how loud it is.
 */
final class Voice extends AbstractTickableSoundInstance {

    private final Entity singer;
    private final Supplier<Vec3> place;
    /** From here on nobody hears it, in blocks. */
    private final double reach;
    private final float loudness;

    Voice(Entity singer, Identifier sound, double reach, float loudness) {
        this(singer, singer::position, sound, new double[] { reach, loudness });
    }

    /** @param strength how far one hears it, and how loud it is */
    private Voice(Entity singer, Supplier<Vec3> place, Identifier sound, double[] strength) {
        super(SoundEvent.createVariableRangeEvent(sound), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.singer = singer;
        this.place = place;
        reach = strength[0];
        loudness = (float) strength[1];
        attenuation = Attenuation.NONE;
        tick();
    }

    /** The same voice from another place than Minecraft thinks its owner is. */
    Voice from(Supplier<Vec3> other) {
        return new Voice(singer, other, getIdentifier(), new double[] { reach, loudness });
    }

    Voice pitch(float pitch) {
        this.pitch = pitch;
        return this;
    }

    @Override
    public void tick() {
        Vec3 now = place.get();
        x = now.x;
        y = now.y;
        z = now.z;
        Entity listener = Minecraft.getInstance()
            .getCameraEntity();
        double distance = listener == null ? reach
            : listener.position()
                .distanceTo(now);
        volume = loudness * (float) Math.max(0, 1 - distance / reach);
        if (singer.isRemoved()) stop();
    }
}
