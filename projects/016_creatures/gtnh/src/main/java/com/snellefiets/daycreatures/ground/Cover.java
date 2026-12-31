package com.snellefiets.daycreatures.ground;

import net.minecraft.block.material.Material;
import net.minecraft.world.World;

/** Where a small animal is hard to see: in high grass, between flowers, under a bush. */
final class Cover {

    private Cover() {}

    /** @param y of its feet */
    static boolean isAt(World world, int x, int y, int z) {
        Material around = world.getBlock(x, y, z)
            .getMaterial();
        if (around == Material.plants || around == Material.vine) return true;
        return world.getBlock(x, y + 1, z)
            .getMaterial() == Material.leaves;
    }

    static boolean hides(EntityGroundAnimal animal) {
        return isAt(
            animal.worldObj,
            (int) Math.floor(animal.posX),
            (int) Math.floor(animal.posY + 0.1),
            (int) Math.floor(animal.posZ));
    }
}
