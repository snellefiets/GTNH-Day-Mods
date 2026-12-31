package com.snellefiets.daycreatures.ground;

import java.util.Random;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;

import com.snellefiets.daycreatures.place.Waters;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.swim.Buoyancy;
import com.snellefiets.daycreatures.swim.Glide;

/** Moves an animal in the water, without Minecraft's physics. Walls, ice and boats still stop it. Server only. */
final class Swimmer {

    /** So far above the water it still counts as in it, in blocks. When the level drops it follows. */
    private static final double ABOVE = 0.3;
    private static final double AT_THE_SURFACE = 0.08;
    /** From its feet, so that the block it is in is that of its body. In blocks. */
    private static final double BODY = 0.1;
    private static final int DROPS = 12;

    private final EntityGroundAnimal animal;
    private final Glide glide = new Glide();
    final Waters waters;
    private double surface;
    private int lookedAt = -1;

    Swimmer(EntityGroundAnimal animal) {
        this.animal = animal;
        waters = Wildlife.of(animal.level()).waters;
    }

    /** Is there water around it that carries it? */
    boolean isInWater() {
        return surface() != Waters.NONE;
    }

    /** How high the water stands where it is, {@link Waters#NONE} if there is too little to swim in. */
    double surface() {
        if (lookedAt == animal.tickCount) return surface;
        lookedAt = animal.tickCount;
        surface = waters.surface(animal.getX(), animal.getY() + BODY, animal.getZ());
        boolean isAbove = animal.getY() > surface + ABOVE;
        if (isAbove || !waters.isSwimmable(animal.getX(), surface, animal.getZ())) surface = Waters.NONE;
        return surface;
    }

    /** x, the surface and z. */
    double[] here() {
        return new double[] { animal.getX(), surface(), animal.getZ() };
    }

    /** From the surface down to the ground. */
    double depth() {
        return waters.depth(animal.getX(), surface(), animal.getZ());
    }

    boolean hasAir() {
        return waters.hasAir(animal.getX(), surface(), animal.getZ());
    }

    boolean isAtSurface() {
        return surface() - Buoyancy.DRAUGHT - animal.getY() < AT_THE_SURFACE;
    }

    double distance(double[] to) {
        return Math.hypot(to[0] - animal.getX(), to[to.length - 1] - animal.getZ());
    }

    /** It swims on in the direction it has come from. */
    void enter() {
        if (animal.pose()
            .isInWater()) {
            return;
        }
        glide.face(Math.toRadians(animal.getYRot() + 90));
        splash();
    }

    /**
     * One tick on the way to a point.
     *
     * @param to    x and z
     * @param speed in blocks per tick
     * @param below so far under the surface, in blocks
     */
    void swim(double[] to, double speed, double below) {
        move(glide.towards(to[0] - animal.getX(), to[1] - animal.getZ(), speed), below);
        turnBody();
    }

    /** Lets itself be carried. */
    void drift(double x, double z) {
        double[] own = glide.slowDown();
        move(new double[] { own[0] + x, own[1] + z }, 0);
    }

    /** Turns its whole body, slowly. */
    void turnTo(Entity other) {
        glide.turnTo(Math.atan2(other.getZ() - animal.getZ(), other.getX() - animal.getX()));
        turnBody();
    }

    private void turnBody() {
        animal.setYRot((float) Math.toDegrees(glide.angle()) - 90);
        animal.yBodyRot = animal.getYRot();
    }

    private void move(double[] step, double below) {
        animal.move(MoverType.SELF, new Vec3(step[0], Buoyancy.step(animal.getY(), surface(), below), step[1]));
        lookedAt = -1;
    }

    void splash() {
        Random random = animal.dice();
        animal.playSound(SoundEvents.GENERIC_SPLASH, 0.2F, 1.3F + random.nextFloat() * 0.4F);
        drip();
    }

    /** Some drops, without a sound. */
    void drip() {
        if (!isInWater() || !hasAir()) return;
        double spread = animal.getBbWidth() / 2;
        ((ServerLevel) animal.level()).sendParticles(
            ParticleTypes.SPLASH,
            animal.getX(),
            surface(),
            animal.getZ(),
            DROPS,
            spread,
            0,
            spread,
            0.1);
    }
}
