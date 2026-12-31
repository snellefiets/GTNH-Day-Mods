package com.snellefiets.daycreatures.life;

import net.minecraft.world.entity.Entity;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;

/** What the life of an animal needs to know about the world around it. */
public interface Surroundings {

    /** Is a player looking there who is no further away than this, in blocks? */
    boolean seen(Entity animal, double visible);

    /** From there to the closest player, in blocks. */
    double nearestPlayer(double x, double z);

    /**
     * It has died, and something is left of it.
     *
     * @param uneaten how much of it is still there, 0 to 1
     */
    void leaveRemains(EntitySmallAnimal animal, Species species, float uneaten);
}
