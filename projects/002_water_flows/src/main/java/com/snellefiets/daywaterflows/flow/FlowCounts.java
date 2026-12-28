package com.snellefiets.daywaterflows.flow;

import java.util.function.ToLongFunction;

import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/** Counts for the command. It only reads, but through whole chunks, so nothing else should ask here all the time. */
public final class FlowCounts {

    private static final int PER_SECTION = 16 * 256;

    private final LiquidFlow flow;

    FlowCounts(LiquidFlow flow) {
        this.flow = flow;
    }

    /** Active blocks in all loaded chunks. */
    public long active() {
        return sum(flow.loaded.all(), ChunkData::activeCount);
    }

    /** And of those the ones in the chunks near a player. */
    public long activeNear() {
        return sum(flow.nearAndFar.near(), ChunkData::activeCount);
    }

    public long activeAround(int chunkX, int chunkZ, int radius) {
        return sumAround(chunkX, chunkZ, radius, ChunkData::activeCount);
    }

    /** Loaded chunks that are not sealed yet. */
    public long notReady() {
        return sum(flow.loaded.all(), data -> data.isReady() ? 0 : 1);
    }

    /** All steps of this liquid around a chunk, also those for which there is no room at the moment. */
    public long steps(FlowingLiquid liquid, int chunkX, int chunkZ, int radius) {
        return leftoverSteps(liquid, chunkX, chunkZ, radius)
            + sumAround(chunkX, chunkZ, radius, data -> stepsInBlocks(data, liquid));
    }

    /** And of those the ones for which there is no room at the moment. */
    public long leftoverSteps(FlowingLiquid liquid, int chunkX, int chunkZ, int radius) {
        return sumAround(chunkX, chunkZ, radius, data -> data.leftovers.sum(liquid));
    }

    private static long stepsInBlocks(ChunkData data, FlowingLiquid liquid) {
        long sum = 0;
        for (ExtendedBlockStorage section : data.chunk.getBlockStorageArray()) {
            sum += section == null || section.isEmpty() ? 0 : stepsInBlocks(section, liquid);
        }
        return sum;
    }

    private static long stepsInBlocks(ExtendedBlockStorage section, FlowingLiquid liquid) {
        long sum = 0;
        for (int spot = 0; spot < PER_SECTION; spot++) {
            int x = ChunkData.x(spot);
            int y = ChunkData.y(spot);
            int z = ChunkData.z(spot);
            if (liquid.is(section.getBlockByExtId(x, y, z))) {
                sum += FlowingLiquid.steps(section.getExtBlockMetadata(x, y, z));
            }
        }
        return sum;
    }

    private static long sum(Iterable<ChunkData> chunks, ToLongFunction<ChunkData> count) {
        long sum = 0;
        for (ChunkData data : chunks) {
            sum += count.applyAsLong(data);
        }
        return sum;
    }

    private long sumAround(int chunkX, int chunkZ, int radius, ToLongFunction<ChunkData> count) {
        long[] sum = { 0 };
        flow.loaded.forEachAround(chunkX, chunkZ, radius, data -> sum[0] += count.applyAsLong(data));
        return sum[0];
    }
}
