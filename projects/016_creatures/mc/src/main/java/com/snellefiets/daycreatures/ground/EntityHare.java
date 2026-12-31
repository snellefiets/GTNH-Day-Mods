package com.snellefiets.daycreatures.ground;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.DayCreaturesEntities;

/** Lives in meadows and at the edge of the woods. Ducks, waits until the last moment and then runs in zigzags. */
public class EntityHare extends EntityGroundAnimal {

    public EntityHare(Level world) {
        super(DayCreaturesEntities.HARE, world, Manners.HARE);
    }

    @Override
    EntityGroundAnimal another() {
        return new EntityHare(level());
    }

    /** Now and then a piece of leather. Too little to make it worth breeding them. */
    @Override
    protected void dropFewItems(ServerLevel level, boolean byPlayer) {
        if (byPlayer && scale() == 1 && dice().nextBoolean()) spawnAtLocation(level, Items.LEATHER);
    }
}
