package com.snellefiets.daywaterflows.sealing;

import net.minecraft.init.Blocks;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import com.snellefiets.daywaterflows.compat.BubbleColumns;
import com.snellefiets.daywaterflows.config.GapsConfig;
import com.snellefiets.daywaterflows.config.SealingConfig;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.ExtraFeature;
import com.snellefiets.daywaterflows.flow.FlowWorld;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidFlow;
import com.snellefiets.daywaterflows.gaps.LeakyBlocks;

import it.unimi.dsi.fastutil.ints.IntArrayList;

/**
 * Gives the waters in every chunk a tight border once, as soon as everything around it is there. After that it may flow
 * there. Until the last step the chunk counts as a wall for everyone else. If it breaks off before that, it starts over
 * the next time. It does not touch what is standing still right now.
 */
final class ChunkSealer implements ISealingWorld {

    private static final int WORLD_HEIGHT = 256;

    private final LiquidFlow flow;
    private final SealingQueue queue;
    /** For everything that has already had its turn once. */
    private final LeakSealer leaks;
    private final SealingRules rules = new SealingRules(GapsConfig.distance);
    /** The chunk that has its turn right now, and its 8 neighbors. */
    private final ChunkData[] surroundings = new ChunkData[9];
    /** {@code null} if none has its turn right now. */
    private ChunkData data;
    private int height;
    private boolean isIdle;
    /** What may be able to flow afterwards. */
    private final IntArrayList openSpots = new IntArrayList();

    ChunkSealer(LiquidFlow flow, LeakSealer leaks) {
        this.flow = flow;
        this.leaks = leaks;
        // If it only lacks something that is standing still right now, it only gets a turn when that is switched on
        queue = new SealingQueue(
            flow.loaded,
            SealingConfig.rings,
            flow::toNearestPlayer,
            there -> flow.switches.isMissingIn(there),
            flow::isGenerated);
    }

    void chunkLoaded(ChunkData added) {
        queue.loaded(added);
    }

    void chunkUnloaded(ChunkData gone) {
        queue.unloaded(gone);
        for (ChunkData one : surroundings) {
            if (one == gone) {
                data = null;
            }
        }
    }

    /** Something has changed next to this liquid, maybe in a piece that is already done. */
    void changed(ChunkData there, int spot) {
        if (there == data) {
            openSpots.add(spot);
        }
    }

    /** Does this spot lie in the started chunk or right next to it? */
    boolean bordersOn(int x, int z) {
        if (data == null) {
            return false;
        }
        int inChunkX = x - (data.chunk.xPosition << 4);
        int inChunkZ = z - (data.chunk.zPosition << 4);
        return inChunkX >= -1 && inChunkX <= 16 && inChunkZ >= -1 && inChunkZ <= 16;
    }

    /** The started chunk was meant for something other than what is running now. */
    void switchOver() {
        data = null;
        queue.switchOver();
    }

    /** Was there nothing more to do the last time? */
    boolean isIdle() {
        return isIdle;
    }

    void tick() {
        isIdle = false;
        while (!isIdle && !flow.clock.isUp()) {
            advance();
        }
    }

    /** The next chunk, one piece of it or its end. */
    private void advance() {
        if (data == null) {
            begin();
        } else if (height < WORLD_HEIGHT) {
            sealLayers();
        } else {
            finish();
        }
    }

    private void begin() {
        data = queue.take();
        isIdle = data == null;
        if (isIdle) {
            return;
        }
        height = 0;
        openSpots.clear();
        int n = 0;
        for (int z = -1; z <= 1; z++) {
            for (int x = -1; x <= 1; x++) {
                surroundings[n++] = flow.chunk(data.chunk.xPosition + x, data.chunk.zPosition + z);
            }
        }
    }

    private void sealLayers() {
        int section = height >> 4;
        if (height % 16 == 0) {
            BubbleColumns.convertAll(flow, data, section);
        }
        if (!isEmpty(section)) {
            rules.process(this, data.chunk.xPosition << 4, height, data.chunk.zPosition << 4);
        }
        height += SealingRules.HEIGHT;
    }

    private void finish() {
        ChunkData done = data;
        data = null;
        if (done.isUntouched()) {
            leaks.sealedFirstTime(done);
        }
        flow.letFlow(done, openSpots);
        leaks.chunkReady(done);
    }

    /** The neighbors count too, because their sources could run out into here. */
    private boolean isEmpty(int section) {
        for (ChunkData one : surroundings) {
            ExtendedBlockStorage blocks = one.chunk.getBlockStorageArray()[section];
            if (blocks != null && !blocks.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    // View of the rules -----------------------------------------------------------------------

    private ChunkData dataAt(int x, int z) {
        return surroundings[((z >> 4) - data.chunk.zPosition + 1) * 3 + (x >> 4) - data.chunk.xPosition + 1];
    }

    @Override
    public int read(int x, int y, int z) {
        if (y < 0 || y >= WORLD_HEIGHT) {
            return NONE;
        }
        Chunk chunk = dataAt(x, z).chunk;
        FlowingLiquid liquid = FlowingLiquids.of(chunk.getBlock(x & 15, y, z & 15));
        if (liquid == null || !flow.switches.isRunning(liquid)) {
            return NONE;
        }
        return chunk.getBlockMetadata(x & 15, y, z & 15) == 0 ? liquid.index + 1 : -liquid.index - 1;
    }

    private static FlowingLiquid liquid(int liquid) {
        return FlowingLiquids.all()[liquid - 1];
    }

    @Override
    public boolean isFree(int x, int y, int z) {
        Chunk chunk = dataAt(x, z).chunk;
        return y >= 0 && y < WORLD_HEIGHT
            && FlowWorld.isFree(chunk.getBlock(x & 15, y, z & 15), chunk.getBlockMetadata(x & 15, y, z & 15));
    }

    /** Also while the player has not been asked yet whether water should seep in this world. */
    @Override
    public boolean isOpen(int x, int y, int z, int side) {
        if (y < 0 || y >= WORLD_HEIGHT || !ExtraFeature.LEAKY_BLOCKS.isSwitchedOn() || isFree(x, y, z)) {
            return false;
        }
        Chunk chunk = dataAt(x, z).chunk;
        return LeakyBlocks.isOpen(flow.world, x, y, z, chunk.getBlock(x & 15, y, z & 15), side);
    }

    @Override
    public boolean isReady(int liquid, int x, int z) {
        return dataAt(x, z).isReady(liquid(liquid));
    }

    @Override
    public boolean needsSeal(int liquid) {
        return liquid(liquid).needsSeal;
    }

    @Override
    public void clear(int x, int y, int z) {
        flow.blocks.set(x, y, z, Blocks.air);
        flow.waker.clearedAway(x, y, z);
    }

    @Override
    public void seal(int x, int y, int z) {
        flow.blocks.dropWashedAway(x, y, z);
        flow.blocks.set(x, y, z, SealMaterial.at(flow.world, x, y, z));
    }

    @Override
    public void staysOpen(int x, int y, int z) {
        openSpots.add(ChunkData.spot(x, y, z));
    }
}
