package com.snellefiets.daycreatures.ground;

import net.minecraft.init.Items;
import net.minecraft.world.World;

/** Lives in meadows and at the edge of the woods. Ducks, waits until the last moment and then runs in zigzags. */
public class EntityHare extends EntityGroundAnimal {

    public EntityHare(World world) {
        super(world, Manners.HARE);
    }

    @Override
    EntityGroundAnimal another() {
        return new EntityHare(worldObj);
    }

    /** Now and then a piece of leather. Too little to make it worth breeding them. */
    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        if (byPlayer && !isChild() && rand.nextBoolean()) dropItem(Items.leather, 1);
    }

    @Override
    public boolean isChild() {
        return scale() < 1;
    }
}
