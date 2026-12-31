package com.snellefiets.daycreatures.bird;

import net.minecraft.world.World;

/** A robin, see {@link BirdKind#ROBIN}. */
public class EntityRobin extends EntityBird {

    public EntityRobin(World world) {
        super(world, BirdKind.ROBIN);
    }
}
