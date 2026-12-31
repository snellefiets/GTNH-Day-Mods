package com.snellefiets.daycreatures.ground;

import net.minecraft.init.Items;
import net.minecraft.world.World;

/** Lives at the edge of the woods, mostly with one or two others. When one of them leaps off, all of them do. */
public class EntityDeer extends EntityGroundAnimal {

    private static final int BUCK = 1;
    /** All of the young look the same. */
    private static final int FAWN = 2;

    public EntityDeer(World world) {
        super(world, Manners.DEER);
    }

    @Override
    EntityGroundAnimal another() {
        return new EntityDeer(worldObj);
    }

    public boolean hasAntlers() {
        return coat() == BUCK && scale() == 1;
    }

    @Override
    public int picture() {
        return scale() < 1 ? FAWN : coat();
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        if (byPlayer && scale() == 1) dropItem(Items.leather, 1);
    }
}
