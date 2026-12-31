package com.snellefiets.daycreatures.seat;

import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import cpw.mods.fml.common.Loader;

/** What burns, stings or gives a shock. */
final class Hurts {

    private static final boolean GREGTECH = Loader.isModLoaded("gregtech");

    private Hurts() {}

    static boolean touching(World world, int x, int y, int z) {
        Material material = world.getBlock(x, y, z)
            .getMaterial();
        if (material == Material.lava || material == Material.fire || material == Material.cactus) return true;
        return GREGTECH && GregTechPipes.hurts(world.getTileEntity(x, y, z));
    }
}
