package com.snellefiets.daywaterflows.flow;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Changes blocks without any neighbor hearing about it. The mod tells them itself as soon as everything is in place,
 * that way nothing gets in between while an amount is on its way.
 */
public final class BlockWriter {

    /** Minecraft only tells the clients. */
    private static final int SILENTLY = 2;

    private final WorldServer world;
    private final LoadedChunks loaded;
    private boolean isWriting;

    BlockWriter(WorldServer world, LoadedChunks loaded) {
        this.world = world;
        this.loaded = loaded;
    }

    /** Is the mod changing something itself right now? Then there is nothing to wake and nothing to save. */
    public boolean isWriting() {
        return isWriting;
    }

    /** @return {@code false} if someone does not allow it */
    public boolean set(int x, int y, int z, Block replacement) {
        isWriting = true;
        try {
            return world.setBlock(x, y, z, replacement, 0, SILENTLY);
        } finally {
            isWriting = false;
        }
    }

    /**
     * The same with liquid. Only when air turns into water or the other way round does Minecraft have to recalculate
     * the light.
     */
    boolean set(int x, int y, int z, FlowingLiquid liquid, int steps) {
        if (steps == 0) {
            return set(x, y, z, Blocks.air);
        }
        int metadata = FlowingLiquid.metadata(steps);
        isWriting = true;
        try {
            return world.getBlock(x, y, z) == liquid.still
                ? world.setBlockMetadataWithNotify(x, y, z, metadata, SILENTLY)
                : world.setBlock(x, y, z, liquid.still, metadata, SILENTLY);
        } finally {
            isWriting = false;
        }
    }

    /** Sets a block as anyone else would. Liquid gives way to it. */
    boolean setLikeOthers(int x, int y, int z, Block replacement) {
        return world.setBlock(x, y, z, replacement, 0, SILENTLY);
    }

    /** Drops the item of something that is about to be washed away. */
    public void dropWashedAway(int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (block != Blocks.air) {
            block.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
        }
    }

    /** Tells the six neighbors that something has changed here. */
    void tellNeighbors(int x, int y, int z, Block before) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            tell(x + side.offsetX, y + side.offsetY, z + side.offsetZ, before);
        }
    }

    /** A single block, and only in a loaded chunk. Minecraft itself would load it. */
    void tell(int x, int y, int z, Block changed) {
        if (loaded.at(x >> 4, z >> 4) != null) {
            world.notifyBlockOfNeighborChange(x, y, z, changed);
        }
    }
}
