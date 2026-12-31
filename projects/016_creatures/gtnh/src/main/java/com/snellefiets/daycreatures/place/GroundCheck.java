package com.snellefiets.daycreatures.place;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBasePressurePlate;
import net.minecraft.block.material.Material;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** Cuts a path off before it leads into a house, into danger or into a pit. */
public final class GroundCheck {

    private GroundCheck() {}

    /**
     * Shortens the path to its good part. An animal that is already under a roof, in the water or in the mud may find
     * its way out.
     */
    public static void cut(World world, BlockLook look, PathEntity path) {
        boolean inside = true;
        boolean sinking = true;
        for (int i = 0; i < path.getCurrentPathLength(); i++) {
            PathPoint point = path.getPathPointFromIndex(i);
            boolean covered = Shelter.covered(look, point.xCoord, point.yCoord, point.zCoord);
            inside &= covered;
            boolean swallowed = isSwallowed(look, point);
            sinking &= swallowed;
            boolean isBad = covered && !inside || swallowed && !sinking
                || dangerous(world, point.xCoord, point.yCoord, point.zCoord);
            if (i > 0 && (isBad || jumpsIntoPit(look, path.getPathPointFromIndex(i - 1), point))) {
                path.setCurrentPathLength(i);
                return;
            }
        }
    }

    /** One block down is fine, it can get up there again. */
    private static boolean jumpsIntoPit(BlockLook look, PathPoint from, PathPoint to) {
        return from.yCoord - to.yCoord > 1 && Pit.isTrap(look, to.xCoord, to.yCoord, to.zCoord);
    }

    /** Minecraft only knows water, not the oil and the mud of other mods. */
    private static boolean isSwallowed(BlockLook look, PathPoint point) {
        Kind there = look.kind(point.xCoord, point.yCoord, point.zCoord);
        Kind below = look.kind(point.xCoord, point.yCoord - 1, point.zCoord);
        return there.swallows() || below.swallows();
    }

    static boolean dangerous(World world, int x, int y, int z) {
        if (avoided(world.getBlock(x, y, z)) || avoided(world.getBlock(x, y - 1, z))) return true;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                Material material = world.getBlock(x + dx, y, z + dz)
                    .getMaterial();
                if (material == Material.cactus || material == Material.lava || material == Material.fire) return true;
            }
        }
        return false;
    }

    /** Heavy pressure plates count every creature, so walking around all of them is the only way. */
    private static boolean avoided(Block block) {
        Material material = block.getMaterial();
        return block instanceof BlockBasePressurePlate || material == Material.fire
            || material == Material.lava
            || material == Material.portal
            || material == Material.web;
    }
}
