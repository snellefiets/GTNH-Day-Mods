package com.snellefiets.daycreatures.client;

import net.minecraft.util.Mth;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;

/** How an animal moves right now, somewhere between two ticks. Angles in degrees. */
final class Motion {

    final float partialTicks;
    /** Since it is in the world, in ticks. */
    final float age;
    /** How far the legs have come. */
    final float way;
    /** From 0, standing, to 1. */
    final float pace;
    final float bodyYaw;
    /** Seen from the body. */
    final float headYaw;
    final float pitch;

    Motion(EntitySmallAnimal animal, float partialTicks) {
        this.partialTicks = partialTicks;
        age = animal.tickCount + partialTicks;
        way = animal.walkAnimation.position(partialTicks);
        pace = animal.walkAnimation.speed(partialTicks);
        bodyYaw = Mth.rotLerp(partialTicks, animal.yBodyRotO, animal.yBodyRot);
        headYaw = Mth.wrapDegrees(Mth.rotLerp(partialTicks, animal.yHeadRotO, animal.yHeadRot) - bodyYaw);
        pitch = animal.getXRot(partialTicks);
    }
}
