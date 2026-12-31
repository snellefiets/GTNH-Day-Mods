package com.snellefiets.daycreatures.animal;

import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;

/** Where a resting animal looks: at somebody, or here and there. */
public final class Gaze {

    // In degrees per tick
    private static final float QUICK_TURN = 20;
    private static final float QUICK_NOD = 40;
    private static final float TURN = 15;
    private static final float NOD = 20;

    private final EntityLiving animal;
    private Entity watched;
    private int left;
    private double x;
    private double z;

    public Gaze(EntityLiving animal) {
        this.animal = animal;
    }

    public void watch(Entity entity) {
        watched = entity;
    }

    /** Call once per tick. */
    public void tick() {
        if (watched != null && !watched.isDead) {
            animal.getLookHelper()
                .setLookPositionWithEntity(watched, QUICK_TURN, QUICK_NOD);
            return;
        }
        if (--left < 0) turn(animal.getRNG());
        animal.getLookHelper()
            .setLookPosition(animal.posX + x, animal.posY + 0.3, animal.posZ + z, TURN, NOD);
    }

    private void turn(Random random) {
        left = 20 + random.nextInt(60);
        double angle = random.nextDouble() * Math.PI * 2;
        x = Math.cos(angle) * 5;
        z = Math.sin(angle) * 5;
    }
}
