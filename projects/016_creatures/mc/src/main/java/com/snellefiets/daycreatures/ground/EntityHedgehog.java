package com.snellefiets.daycreatures.ground;

import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.DayCreaturesEntities;

/** Comes out at dusk and sniffs for beetles. It never runs away, it rolls up, and not even the fox knows what to do. */
public class EntityHedgehog extends EntityGroundAnimal {

    public EntityHedgehog(Level world) {
        super(DayCreaturesEntities.HEDGEHOG, world, Manners.HEDGEHOG);
    }

    @Override
    EntityGroundAnimal another() {
        return new EntityHedgehog(level());
    }
}
