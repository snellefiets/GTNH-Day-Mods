package com.snellefiets.daycreatures.bird;

import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.DayCreaturesEntities;

/** A robin, see {@link BirdKind#ROBIN}. */
public class EntityRobin extends EntityBird {

    public EntityRobin(Level world) {
        super(DayCreaturesEntities.ROBIN, world, BirdKind.ROBIN);
    }
}
