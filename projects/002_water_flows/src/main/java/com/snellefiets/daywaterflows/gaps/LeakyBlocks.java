package com.snellefiets.daywaterflows.gaps;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import com.snellefiets.daylib.api.BlockShape;
import com.snellefiets.daylib.api.DoorState;
import com.snellefiets.daywaterflows.config.GapsConfig;

/**
 * Which blocks water seeps through. They do not fill their space, like a pipe, a fence or an open door. The water
 * itself can never stand in them.
 */
public final class LeakyBlocks {

    private static ListedBlocks alsoLeaky;
    private static ListedBlocks watertight;

    private LeakyBlocks() {}

    /** All blocks have to be known by now. */
    public static void setUp() {
        alsoLeaky = new ListedBlocks(GapsConfig.alsoLeaky);
        watertight = new ListedBlocks(GapsConfig.watertight);
    }

    /**
     * Only ask for blocks that stay where they are when water comes.
     *
     * @param side as in {@link com.snellefiets.daywaterflows.flow.Sides}
     */
    public static boolean isOpen(World world, int x, int y, int z, Block block, int side) {
        if (block.getMaterial()
            .isLiquid() || watertight.contains(block)) {
            return false;
        }
        if (alsoLeaky.contains(block)) {
            return true;
        }
        if (isAlwaysTight(block)) {
            return false;
        }
        if (GregTechGaps.knows(block)) {
            return GregTechGaps.isOpen(world, x, y, z, side);
        }
        DoorState door = DoorState.at(world, x, y, z, block);
        if (door != DoorState.NONE) {
            return door == DoorState.OPEN;
        }
        return hasGaps(block) || !BlockShape.fillsBlock(world, x, y, z, block);
    }

    /** People build basins from stairs and slabs, and leaves touch the water of every lake in a forest. */
    private static boolean isAlwaysTight(Block block) {
        Material material = block.getMaterial();
        return block.isOpaqueCube() || material == Material.leaves
            || material == Material.portal
            || block instanceof BlockStairs
            || block instanceof BlockSlab
            || material == Material.glass && !isCable(block);
    }

    /** Pipes of BuildCraft and cables of AE2 call themselves glass. */
    private static boolean isCable(Block block) {
        return block.hasTileEntity(0);
    }

    /** Their bounds may cover a whole block, but there is always room beside them. */
    private static boolean hasGaps(Block block) {
        return !block.getMaterial()
            .blocksMovement() || block instanceof BlockFence
            || block instanceof BlockWall
            || block instanceof BlockPane
            || block instanceof BlockHopper;
    }
}
