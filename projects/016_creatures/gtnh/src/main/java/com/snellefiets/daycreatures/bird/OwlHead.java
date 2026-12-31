package com.snellefiets.daycreatures.bird;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;

/** Where a sitting owl looks. Its head turns almost all the way round, the body stays. */
final class OwlHead {

    /** It does not let a human out of its sight that is this close, in blocks. */
    private static final double WATCHES = 20;
    // In degrees
    private static final float FURTHEST = 150;
    private static final float TURN = 14;
    // In ticks
    private static final int SHORTEST_LOOK = 30;
    private static final int LONGEST_LOOK = 120;

    private final EntityOwl owl;
    private final Humans humans;
    /** Seen from the body. */
    private float wish;
    private float turned;
    private int left;

    OwlHead(EntityOwl owl, Humans humans) {
        this.owl = owl;
        this.humans = humans;
    }

    void lookAhead() {
        turned = wish = 0;
        owl.rotationYawHead = owl.rotationYaw;
    }

    void tick() {
        EntityPlayer player = humans.nearest(WATCHES);
        if (player != null) {
            watch(player);
        } else if (left-- <= 0) {
            Random random = owl.getRNG();
            left = SHORTEST_LOOK + random.nextInt(LONGEST_LOOK - SHORTEST_LOOK);
            wish = (random.nextFloat() * 2 - 1) * FURTHEST;
        }
        turned += Math.max(-TURN, Math.min(TURN, wish - turned));
        owl.rotationYawHead = owl.rotationYaw + turned;
    }

    private void watch(EntityPlayer player) {
        float there = EntitySmallAnimal.yaw(player.posX - owl.posX, player.posZ - owl.posZ);
        wish = MathHelper.wrapAngleTo180_float(there - owl.rotationYaw);
        if (Math.abs(wish) <= FURTHEST) return;
        // Even an owl cannot look straight back
        owl.rotationYaw = there;
        turned = wish = 0;
    }
}
