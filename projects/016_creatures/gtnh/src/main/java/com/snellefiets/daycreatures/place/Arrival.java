package com.snellefiets.daycreatures.place;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.life.AnimalLife;

/** How animals of one species come into the world, always where no player sees it. */
public interface Arrival {

    /** Is this area loaded, and is everything known about it? If not, ask again later. */
    boolean isReady(Wildlife wildlife, double x, double z);

    /** Is there still what the animal lives in? */
    boolean suits(Wildlife wildlife, double x, double z);

    /**
     * @return a new animal at a hidden place close to this point, not in the world yet. {@code null} if there is no
     *         such place right now
     */
    AnimalLife arrive(World world, double x, double z);

    /** From the closest player to this point, in blocks. */
    static double nearestPlayer(World world, double x, double z) {
        double nearest = Double.MAX_VALUE;
        for (Object o : world.playerEntities) {
            Entity player = (Entity) o;
            nearest = Math.min(nearest, Math.hypot(player.posX - x, player.posZ - z));
        }
        return nearest;
    }

    /** Are all chunks loaded that far around this point? */
    static boolean isLoaded(Wildlife wildlife, double x, double z, int distance) {
        // In steps shorter than a chunk, so that none is left out
        int step = Math.min(distance, 12);
        for (int dx = -distance; dx <= distance; dx += step) {
            for (int dz = -distance; dz <= distance; dz += step) {
                if (!wildlife.look.loaded((int) Math.floor(x) + dx, (int) Math.floor(z) + dz)) return false;
            }
        }
        return true;
    }
}
