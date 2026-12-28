package com.snellefiets.daywaterflows.displacement;

import net.minecraft.block.Block;

import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;

/** One spot in a loaded chunk at which a liquid may be waiting for room. */
final class LeftoverSpot {

    private static final int CHUNK_BITS = 22;
    private static final int CHUNK_MASK = (1 << CHUNK_BITS) - 1;
    private static final int SPOT_BITS = 16;
    private static final int LIQUID_BITS = 4;

    final ChunkData data;
    final FlowingLiquid liquid;
    final int spot;

    LeftoverSpot(ChunkData data, FlowingLiquid liquid, int spot) {
        this.data = data;
        this.liquid = liquid;
        this.spot = spot;
    }

    int x() {
        return data.worldX(spot);
    }

    int y() {
        return ChunkData.y(spot);
    }

    int z() {
        return data.worldZ(spot);
    }

    Block block() {
        return data.chunk.getBlock(ChunkData.x(spot), y(), ChunkData.z(spot));
    }

    int metadata() {
        return data.chunk.getBlockMetadata(ChunkData.x(spot), y(), ChunkData.z(spot));
    }

    /** This many are waiting here. */
    int steps() {
        return data.leftovers.steps(liquid, spot);
    }

    void change(int by) {
        data.leftovers.change(liquid, spot, by);
    }

    boolean mayRise() {
        return data.leftovers.mayRise(liquid, spot);
    }

    void setMayRise(boolean mayRise) {
        data.leftovers.setMayRise(liquid, spot, mayRise);
    }

    /** Chunk, spot and liquid in one number. */
    long key() {
        long place = (long) (data.chunk.xPosition & CHUNK_MASK) << CHUNK_BITS | data.chunk.zPosition & CHUNK_MASK;
        return (place << SPOT_BITS | spot) << LIQUID_BITS | liquid.index;
    }
}
