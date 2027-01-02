package com.snellefiets.dayblocklabels.label;

import java.util.Arrays;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

/** Asks a block for its size and turns that into a {@link BlockFace}. */
public final class Measuring {

    /** In single player server and client measure the same block and can get in each other's way. */
    private static final int MEASURE_TRIES = 3;

    private Measuring() {}

    static int dx(int side) {
        return ForgeDirection.getOrientation(side).offsetX;
    }

    static int dy(int side) {
        return ForgeDirection.getOrientation(side).offsetY;
    }

    static int dz(int side) {
        return ForgeDirection.getOrientation(side).offsetZ;
    }

    /** @param x block the label lies on */
    public static BlockFace face(IBlockAccess world, int x, int y, int z, int side, int facing) {
        Block block = world.getBlock(x, y, z);
        double[] bounds = bounds(block, world, x, y, z);
        for (int i = 0; i < MEASURE_TRIES; i++) {
            double[] again = bounds(block, world, x, y, z);
            if (Arrays.equals(bounds, again)) break;
            bounds = again;
        }
        return new BlockFace(bounds, side, facing);
    }

    private static double[] bounds(Block block, IBlockAccess world, int x, int y, int z) {
        block.setBlockBoundsBasedOnState(world, x, y, z);
        return new double[] { block.getBlockBoundsMinX(), block.getBlockBoundsMinY(), block.getBlockBoundsMinZ(),
            block.getBlockBoundsMaxX(), block.getBlockBoundsMaxY(), block.getBlockBoundsMaxZ() };
    }
}
