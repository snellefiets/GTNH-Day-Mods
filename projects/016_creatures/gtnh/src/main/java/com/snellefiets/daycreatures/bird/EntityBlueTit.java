package com.snellefiets.daycreatures.bird;

import net.minecraft.world.World;

/** A blue tit, see {@link BirdKind#BLUE_TIT}. */
public class EntityBlueTit extends EntityBird {

    public EntityBlueTit(World world) {
        super(world, BirdKind.BLUE_TIT);
    }
}
