package com.snellefiets.daylib.api;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/** Tells whether a block takes up its whole space. */
public final class BlockShape {

    /** Farmland and paths are a little lower than a block, but nothing gets past them. */
    private static final double ALMOST_FULL = 0.9;
    /** Cables in all six directions reach every side of a block, and still there is mostly air. */
    private static final double MOSTLY_AIR = 0.4;

    private BlockShape() {}

    /**
     * Goes by what an entity would bump into. Stairs, slabs and fences may claim to be full, so check for those first.
     * Never loads a chunk.
     *
     * @param block the block at this position
     */
    public static boolean fillsBlock(World world, int x, int y, int z, Block block) {
        // A chest looks at its neighbours for this, and at the edge of loaded land that would load more of it
        if (!world.checkChunksExist(x - 1, y, z - 1, x + 1, y, z + 1)) return isUsuallyFull(block);
        block.setBlockBoundsBasedOnState(world, x, y, z);
        AxisAlignedBB box = block.getCollisionBoundingBoxFromPool(world, x, y, z);
        return box != null && isFull(box) && isSolid(partsOf(world, x, y, z, block));
    }

    /** Cables of AE2 and pipes of BuildCraft claim a whole block, only their single parts tell the truth. */
    private static List<AxisAlignedBB> partsOf(World world, int x, int y, int z, Block block) {
        List<AxisAlignedBB> parts = new ArrayList<>();
        AxisAlignedBB wholeBlock = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
        block.addCollisionBoxesToList(world, x, y, z, wholeBlock, parts, null);
        return parts;
    }

    /** @param parts empty if the block has nothing to say about them */
    static boolean isSolid(List<AxisAlignedBB> parts) {
        if (parts.isEmpty()) return true;
        AxisAlignedBB around = parts.get(0);
        double volume = 0;
        for (AxisAlignedBB part : parts) {
            around = around.func_111270_a(part);
            volume += (part.maxX - part.minX) * (part.maxY - part.minY) * (part.maxZ - part.minZ);
        }
        return isFull(around) && volume >= MOSTLY_AIR;
    }

    private static boolean isUsuallyFull(Block block) {
        return isFull(
            block.getBlockBoundsMaxX() - block.getBlockBoundsMinX(),
            block.getBlockBoundsMaxY() - block.getBlockBoundsMinY(),
            block.getBlockBoundsMaxZ() - block.getBlockBoundsMinZ());
    }

    private static boolean isFull(AxisAlignedBB box) {
        return isFull(box.maxX - box.minX, box.maxY - box.minY, box.maxZ - box.minZ);
    }

    static boolean isFull(double width, double height, double depth) {
        return width >= ALMOST_FULL && height >= ALMOST_FULL && depth >= ALMOST_FULL;
    }
}
