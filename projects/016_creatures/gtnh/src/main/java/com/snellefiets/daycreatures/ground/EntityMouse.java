package com.snellefiets.daycreatures.ground;

import net.minecraft.world.World;

/** Lives wherever grass grows. Scurries from one flower to the next and is hardly ever out in the open. */
public class EntityMouse extends EntityGroundAnimal {

    public EntityMouse(World world) {
        super(world, Manners.MOUSE);
    }

    @Override
    EntityGroundAnimal another() {
        return new EntityMouse(worldObj);
    }
}
