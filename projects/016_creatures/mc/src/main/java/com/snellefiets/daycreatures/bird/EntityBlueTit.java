package com.snellefiets.daycreatures.bird;

import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.DayCreaturesEntities;

/** A blue tit, see {@link BirdKind#BLUE_TIT}. */
public class EntityBlueTit extends EntityBird {

    public EntityBlueTit(Level world) {
        super(DayCreaturesEntities.BLUE_TIT, world, BirdKind.BLUE_TIT);
    }
}
