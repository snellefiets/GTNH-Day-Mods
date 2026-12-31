package com.snellefiets.daycreatures.ground;

import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.world.WorldServer;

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
    private static final String SPLASH = "game.neutral.swim.splash";
    private static final int DROPS = 12;

    private final EntityGroundAnimal animal;
    private final Glide glide = new Glide();
    final Waters waters;
    private double surface;
    private int lookedAt = -1;

    Swimmer(EntityGroundAnimal animal) {
        this.animal = animal;
        waters = Wildlife.of(animal.worldObj).waters;
    }

    /** Is there water around it that carries it? */
    boolean isInWater() {
        return surface() != Waters.NONE;
    }

    /** How high the water stands where it is, {@link Waters#NONE} if there is too little to swim in. */
    double surface() {
        if (lookedAt == animal.ticksExisted) return surface;
        lookedAt = animal.ticksExisted;
        surface = waters.surface(animal.posX, animal.posY + BODY, animal.posZ);
        boolean isAbove = animal.posY > surface + ABOVE;
        if (isAbove || !waters.isSwimmable(animal.posX, surface, animal.posZ)) surface = Waters.NONE;
        return surface;
    }

    /** x, the surface and z. */
    double[] here() {
        return new double[] { animal.posX, surface(), animal.posZ };
    }

    /** From the surface down to the ground. */
    double depth() {
        return waters.depth(animal.posX, surface(), animal.posZ);
    }

    boolean hasAir() {
        return waters.hasAir(animal.posX, surface(), animal.posZ);
    }

    boolean isAtSurface() {
        return surface() - Buoyancy.DRAUGHT - animal.posY < AT_THE_SURFACE;
    }

    double distance(double[] to) {
        return Math.hypot(to[0] - animal.posX, to[to.length - 1] - animal.posZ);
    }

    /** It swims on in the direction it has come from. */
    void enter() {
        if (animal.getPose()
            .isInWater()) {
            return;
        }
        glide.face(Math.toRadians(animal.rotationYaw + 90));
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
        move(glide.towards(to[0] - animal.posX, to[1] - animal.posZ, speed), below);
        turnBody();
    }

    /** Lets itself be carried. */
    void drift(double x, double z) {
        double[] own = glide.slowDown();
        move(new double[] { own[0] + x, own[1] + z }, 0);
    }

    /** Turns its whole body, slowly. */
    void turnTo(Entity other) {
        glide.turnTo(Math.atan2(other.posZ - animal.posZ, other.posX - animal.posX));
        turnBody();
    }

    private void turnBody() {
        animal.rotationYaw = animal.renderYawOffset = (float) Math.toDegrees(glide.angle()) - 90;
    }

    private void move(double[] step, double below) {
        animal.moveEntity(step[0], Buoyancy.step(animal.posY, surface(), below), step[1]);
        lookedAt = -1;
    }

    void splash() {
        Random random = animal.getRNG();
        animal.playSound(SPLASH, 0.2F, 1.3F + random.nextFloat() * 0.4F);
        drip();
    }

    /** Some drops, without a sound. */
    void drip() {
        if (!isInWater() || !hasAir()) return;
        double spread = animal.width / 2;
        ((WorldServer) animal.worldObj)
            .func_147487_a("splash", animal.posX, surface(), animal.posZ, DROPS, spread, 0, spread, 0.1);
    }
}
