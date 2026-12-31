package com.snellefiets.daycreatures.ground;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.DayCreaturesEntities;

/** Lives at the edge of the woods, mostly with one or two others. When one of them leaps off, all of them do. */
public class EntityDeer extends EntityGroundAnimal {

    private static final int BUCK = 1;
    /** All of the young look the same. */
    private static final int FAWN = 2;

    public EntityDeer(Level world) {
        super(DayCreaturesEntities.DEER, world, Manners.DEER);
    }

    @Override
    EntityGroundAnimal another() {
        return new EntityDeer(level());
    }

    public boolean hasAntlers() {
        return coat() == BUCK && scale() == 1;
    }

    @Override
    public int picture() {
        return scale() < 1 ? FAWN : coat();
    }

    @Override
    protected void dropFewItems(ServerLevel level, boolean byPlayer) {
        if (byPlayer && scale() == 1) spawnAtLocation(level, Items.LEATHER);
    }
}
