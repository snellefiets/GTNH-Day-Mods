package com.snellefiets.daywaterflows.compat;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Et Futurum turns full water above soul sand and magma into a bubble column. That is a block of its own, which it then
 * surrounds with water out of nothing. So in the Overworld it does not come into being at all, and what is left from
 * earlier becomes the full block of water again that it was before.
 */
public final class BubbleColumns {

    private static final String MOD = "etfuturum";
    private static final String NAME = "bubble_column";
    private static final int REFILL_METADATA = 1;
    private static final int PER_SECTION = 16 * 256;

    /** {@code null} if the block does not exist in this pack. */
    private static Block column;

    private BubbleColumns() {}

    /** Only in loadComplete, then all blocks are final. */
    public static void setUp() {
        column = GameRegistry.findBlock(MOD, NAME);
        if (column == null && Loader.isModLoaded(MOD)) {
            DayWaterFlows.LOG.warn("Et Futurum has no block {}, bubble columns may create water", NAME);
        }
    }

    /** Does someone want to place one here, where the mod applies? Every changed block asks this. */
    public static boolean isForbidden(World world, int x, int y, int z, Block newBlock, int metadata) {
        boolean mayBeRefill = newBlock == Blocks.flowing_water && metadata == REFILL_METADATA;
        if (column == null || newBlock != column && !mayBeRefill) {
            return false;
        }
        return FlowingLiquids.of(Blocks.water) != null && LiquidFlow.isHere(world)
            && (newBlock == column || isBesideColumn(world, x, y, z));
    }

    /**
     * An old column fills air beside it with flowing water, even before it is converted. Nobody else in the Overworld
     * places it with this number, the mod itself uses still water.
     */
    private static boolean isBesideColumn(World world, int x, int y, int z) {
        return isColumn(world, x - 1, y, z) || isColumn(world, x + 1, y, z)
            || isColumn(world, x, y, z - 1)
            || isColumn(world, x, y, z + 1);
    }

    /** Never loads a chunk for that. */
    private static boolean isColumn(World world, int x, int y, int z) {
        return world.blockExists(x, y, z) && world.getBlock(x, y, z) == column;
    }

    /** An old one? */
    public static boolean isColumn(Block block) {
        return column != null && block == column;
    }

    /** Turns an old column back into water if it is running right now. */
    public static void convert(LiquidFlow flow, int x, int y, int z) {
        FlowingLiquid water = FlowingLiquids.of(Blocks.water);
        if (water != null && flow.switches.isRunning(water)) {
            flow.blocks.set(x, y, z, Blocks.water);
            flow.waker.wakeAround(x, y, z);
        }
    }

    /** All in one section of 16 blocks in height. */
    public static void convertAll(LiquidFlow flow, ChunkData data, int number) {
        ExtendedBlockStorage section = data.chunk.getBlockStorageArray()[number];
        if (column == null || section == null || section.isEmpty()) {
            return;
        }
        for (int inSection = 0; inSection < PER_SECTION; inSection++) {
            int spot = (number * PER_SECTION) + inSection;
            Block block = section.getBlockByExtId(ChunkData.x(spot), ChunkData.y(inSection), ChunkData.z(spot));
            if (isColumn(block)) {
                convert(flow, data.worldX(spot), ChunkData.y(spot), data.worldZ(spot));
            }
        }
    }
}
