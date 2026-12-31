package com.snellefiets.daycreatures.bird;

import java.util.function.Predicate;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import com.snellefiets.daycreatures.mind.Shyness;
import com.snellefiets.daycreatures.place.Arrival;
import com.snellefiets.daycreatures.place.Wildlife;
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
        for (Player player : aviary.world.players()) {
            if (!Wildlife.isNoticed(player)) continue;
            double pace = aviary.wildlife.pace(player);
            double distance = bird.distanceTo(player);
            if (bird.kind.shyness.scares(distance, pace, player.isSprinting(), player.isShiftKeyDown())) {
                return new double[] { player.getX(), player.getY(), player.getZ() };
            }
        }
        return null;
    }

    boolean isCalm(Seat seat) {
        return isCalm(seat.x, seat.y, seat.z);
    }

    boolean isCalm(double x, double y, double z) {
        double kept = bird.kind.keepsAway + SPARE;
        for (Player player : aviary.world.players()) {
            if (Wildlife.isNoticed(player) && player.distanceToSqr(x, y, z) < kept * kept) return false;
        }
        return true;
    }

    /** {@code null} if nobody is this close. */
    Player nearest(double within) {
        return nearest(within, player -> Wildlife.isNoticed((Player) player));
    }

    private Player nearest(double within, Predicate<Entity> counts) {
        return aviary.world.getNearestPlayer(bird.getX(), bird.getY(), bird.getZ(), within, counts);
    }

    /**
     * Will nobody miss this bird?
     *
     * @param heading where it flies away to, {@code null} if it is not leaving
     */
    boolean haveLost(double[] heading) {
        // Whoever only watches counts too, for them it should not vanish either
        if (nearest(FORGOTTEN, anybody -> true) == null) return true;
        return heading != null && isOutOfSight() && isBehind(heading);
    }

    /** Seen from their eyes, as everywhere else. */
    boolean isOutOfSight() {
        for (Player player : aviary.world.players()) {
            double above = bird.getY() - player.getY() - player.getEyeHeight();
            double beside = Math.hypot(bird.getX() - player.getX(), bird.getZ() - player.getZ());
            if (Math.hypot(beside, above) <= bird.kind.visible) return false;
        }
        return true;
    }

    /** Would somebody see it vanish? Where the loaded world ends, the view of the players ends too. */
    boolean areWatching() {
        return Arrival.isLoaded(aviary.wildlife, bird.getX(), bird.getZ(), WORLDS_END)
            && aviary.wildlife.seen(bird, bird.kind.visible);
    }

    /** @param heading x and z of one block in the direction it flies */
    private boolean isBehind(double[] heading) {
        Player player = nearest(-1, anybody -> true);
        if (player == null) return true;
        return (bird.getX() - player.getX()) * heading[0] + (bird.getZ() - player.getZ()) * heading[1] > 0;
    }

    /** Further on nothing moves, there it would hang in the air. */
    boolean isAtTheEdge(double[] heading) {
        if (heading == null) return false;
        double x = bird.getX() + heading[0] * WORLDS_END;
        double z = bird.getZ() + heading[1] * WORLDS_END;
        return !aviary.look.loaded(Mth.floor(x), Mth.floor(z));
    }

    boolean isStanding(Player player) {
        return Shyness.isStanding(aviary.wildlife.pace(player));
    }

    /** x and z of one block straight away from the nearest human. */
    double[] away() {
        Player player = nearest(-1);
        double x = player == null ? 0 : bird.getX() - player.getX();
        double z = player == null ? 0 : bird.getZ() - player.getZ();
        double length = Math.hypot(x, z);
        if (length > 1) return new double[] { x / length, z / length };
        double angle = Wildlife.of(aviary.world).random.nextDouble() * 2 * Math.PI;
        return new double[] { Math.cos(angle), Math.sin(angle) };
    }
}
