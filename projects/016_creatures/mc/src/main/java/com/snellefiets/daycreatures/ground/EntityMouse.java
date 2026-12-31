package com.snellefiets.daycreatures.ground;

import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.DayCreaturesEntities;

/** Lives wherever grass grows. Scurries from one flower to the next and is hardly ever out in the open. */
public class EntityMouse extends EntityGroundAnimal {

    public EntityMouse(Level world) {
        super(DayCreaturesEntities.MOUSE, world, Manners.MOUSE);
    }

    @Override
    EntityGroundAnimal another() {
        return new EntityMouse(level());
    }
}
