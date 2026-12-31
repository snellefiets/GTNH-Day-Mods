package com.snellefiets.daycreatures.ground;

import net.minecraft.world.World;

/** Comes out at dusk and sniffs for beetles. It never runs away, it rolls up, and not even the fox knows what to do. */
public class EntityHedgehog extends EntityGroundAnimal {

    public EntityHedgehog(World world) {
        super(world, Manners.HEDGEHOG);
    }

    @Override
    EntityGroundAnimal another() {
        return new EntityHedgehog(worldObj);
    }
}
