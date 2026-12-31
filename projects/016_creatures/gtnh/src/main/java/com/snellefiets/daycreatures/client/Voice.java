package com.snellefiets.daycreatures.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.snellefiets.daycreatures.BirdsConfig;

/**
 * A sound that stays with its bird. Minecraft can only make sounds reach further by making them louder, so this one
 * works out by itself how loud it is.
 */
final class Voice extends MovingSound {

    private static final float PERCENT = 100;

    private final Entity singer;
    /** From here on nobody hears it, in blocks. */
    private final double reach;
    private final float loudness;

    Voice(Entity singer, ResourceLocation sound, double reach, float loudness) {
        super(sound);
        this.singer = singer;
        this.reach = reach;
        this.loudness = loudness;
        field_147666_i = AttenuationType.NONE;
        update();
    }

    Voice pitch(float pitch) {
        field_147663_c = pitch;
        return this;
    }

    @Override
    public void update() {
        xPosF = (float) singer.posX;
        yPosF = (float) singer.posY;
        zPosF = (float) singer.posZ;
        Entity listener = Minecraft.getMinecraft().renderViewEntity;
        double distance = listener == null ? reach : listener.getDistanceToEntity(singer);
        float near = (float) Math.max(0, 1 - distance / reach);
        volume = loudness * near * BirdsConfig.voices / PERCENT;
        if (singer.isDead) donePlaying = true;
    }
}
