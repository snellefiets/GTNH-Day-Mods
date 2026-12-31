package com.snellefiets.daycreatures.ground;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.tree.BlockKinds;
import com.snellefiets.daycreatures.tree.WorldLook;

/** Where a small animal is hard to see: in high grass, between flowers, under a bush. */
final class Cover {

    private Cover() {}

    /** @param y of its feet */
    static boolean isAt(Level world, int x, int y, int z) {
        BlockPos feet = new BlockPos(x, y, z);
        return BlockKinds.isPlant(WorldLook.blockAt(world, feet))
            || BlockKinds.isLeaves(WorldLook.blockAt(world, feet.above()));
    }

    static boolean hides(EntityGroundAnimal animal) {
        return isAt(
            animal.level(),
            (int) Math.floor(animal.getX()),
            (int) Math.floor(animal.getY() + 0.1),
            (int) Math.floor(animal.getZ()));
    }
}
