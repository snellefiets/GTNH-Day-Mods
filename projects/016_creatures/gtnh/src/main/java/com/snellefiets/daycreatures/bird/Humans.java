package com.snellefiets.daycreatures.bird;

import net.minecraft.entity.player.EntityPlayer;

import com.snellefiets.daycreatures.mind.Shyness;
import com.snellefiets.daycreatures.place.Arrival;
import com.snellefiets.daycreatures.seat.Seat;

/** What one bird makes of the humans around it. */
final class Humans {

    /** It only lands where a human would still not frighten it, with this much to spare. In blocks. */
    static final double SPARE = 0.3;
    /** A wild bird with nobody this close is gone, in blocks. */
    private static final double FORGOTTEN = 160;
    /** So close to an unloaded chunk it counts as gone, in blocks. */
    private static final int WORLDS_END = 16;

    private final EntityWinged bird;
    private final Aviary aviary;

    Humans(EntityWinged bird, Aviary aviary) {
        this.bird = bird;
        this.aviary = aviary;
    }

    /** x, y and z of somebody who comes too close, {@code null} if there is nobody. */
    double[] danger() {
        for (Object o : aviary.world.playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            if (player.isDead) continue;
            double pace = aviary.wildlife.pace(player);
            double distance = bird.getDistanceToEntity(player);
            if (bird.kind.shyness.scares(distance, pace, player.isSprinting(), player.isSneaking())) {
                return new double[] { player.posX, player.posY, player.posZ };
            }
        }
        return null;
    }

    boolean isCalm(Seat seat) {
        return isCalm(seat.x, seat.y, seat.z);
    }

    boolean isCalm(double x, double y, double z) {
        double kept = bird.kind.keepsAway + SPARE;
        for (Object o : aviary.world.playerEntities) {
            if (((EntityPlayer) o).getDistanceSq(x, y, z) < kept * kept) return false;
        }
        return true;
    }

    /** {@code null} if nobody is this close. */
    EntityPlayer nearest(double within) {
        return aviary.world.getClosestPlayerToEntity(bird, within);
    }

    /**
     * Will nobody miss this bird?
     *
     * @param heading where it flies away to, {@code null} if it is not leaving
     */
    boolean haveLost(double[] heading) {
        if (nearest(FORGOTTEN) == null) return true;
        return heading != null && isOutOfSight() && isBehind(heading);
    }

    /** Seen from their eyes, as everywhere else. */
    boolean isOutOfSight() {
        for (Object o : aviary.world.playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            double above = bird.posY - player.posY - player.getEyeHeight();
            double beside = Math.hypot(bird.posX - player.posX, bird.posZ - player.posZ);
            if (Math.hypot(beside, above) <= bird.kind.visible) return false;
        }
        return true;
    }

    /** Would somebody see it vanish? Where the loaded world ends, the view of the players ends too. */
    boolean areWatching() {
        return Arrival.isLoaded(aviary.wildlife, bird.posX, bird.posZ, WORLDS_END)
            && aviary.wildlife.seen(bird, bird.kind.visible);
    }

    /** @param heading x and z of one block in the direction it flies */
    private boolean isBehind(double[] heading) {
        EntityPlayer player = nearest(-1);
        if (player == null) return true;
        return (bird.posX - player.posX) * heading[0] + (bird.posZ - player.posZ) * heading[1] > 0;
    }

    boolean isStanding(EntityPlayer player) {
        return Shyness.isStanding(aviary.wildlife.pace(player));
    }

    /** x and z of one block straight away from the nearest human. */
    double[] away() {
        EntityPlayer player = nearest(-1);
        double x = player == null ? 0 : bird.posX - player.posX;
        double z = player == null ? 0 : bird.posZ - player.posZ;
        double length = Math.hypot(x, z);
        if (length > 1) return new double[] { x / length, z / length };
        double angle = aviary.world.rand.nextDouble() * 2 * Math.PI;
        return new double[] { Math.cos(angle), Math.sin(angle) };
    }
}
