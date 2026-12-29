package com.snellefiets.daywaterflows.sealing;

import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import com.snellefiets.daywaterflows.config.GapsConfig;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowWorld;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

import it.unimi.dsi.fastutil.longs.LongSet;

/**
 * Looks through one chunk after the other and closes the leaks it finds. From top to bottom, that way a lake comes
 * before the pond below it.
 */
final class LeakScan {

    private static final int PER_SECTION = 16 * 256;
    /** This many blocks at once, then another look at the clock. */
    private static final int ROW = 16;
    /** This many blocks at once while it follows what has run out. */
    private static final int TRACE = 256;
    /** By this fraction what it plans for the next search drops in every tick. */
    private static final int FADES = 32;
    /** If a leak is still found at one spot, someone is removing the blocks again. */
    private static final int MAX_HERE = 16;

    private final LiquidFlow flow;
    private final SealingOrders orders;
    private final Runnable onClosed;
    private final LeakRules rules = new LeakRules(GapsConfig.distance);

    /** {@code null} if none has its turn right now. */
    private ChunkData data;
    private int spot;
    private int foundHere;
    /** A leak has just closed here, and what has run out is not completely marked yet. Otherwise {@code null}. */
    private FlowWorld tracing;
    /** This long the longest search of recent times including placing took, in nanoseconds. */
    private long duration;

    LeakScan(LiquidFlow flow, SealingOrders orders, Runnable onClosed) {
        this.flow = flow;
        this.orders = orders;
        this.onClosed = onClosed;
    }

    // One chunk after the other ---------------------------------------------------------------

    /** A new pass. From now on every spot may get its turn again. */
    void beginPass() {
        rules.begin();
    }

    /** Once per tick. */
    void beginTick() {
        duration -= duration / FADES;
    }

    /** It has flowed on since the last time. */
    void goOn() {
        rules.goOn();
    }

    void begin(ChunkData next) {
        data = next;
        spot = ChunkData.SPOTS - 1;
        foundHere = 0;
    }

    void stop() {
        data = null;
    }

    /** {@code null} if none has its turn right now. */
    ChunkData chunk() {
        return data;
    }

    boolean isIdle() {
        return data == null && tracing == null;
    }

    /** Has it got to the end of its chunk? */
    boolean isThrough() {
        return data != null && spot < 0;
    }

    /**
     * What had run out below the closed leaks has come to rest. From now on it counts like any lake.
     *
     * @return x and z of the chunks in which it lies, each as a position at height 0
     */
    LongSet forgetSpill() {
        LongSet chunks = rules.chunksWithSpill();
        rules.forgetSpill();
        tracing = null;
        return chunks;
    }

    // Looking ---------------------------------------------------------------------------------

    /** @return {@code false} if it only goes on in the next tick */
    boolean advance() {
        if (tracing != null) {
            tracing = rules.trace(tracing, TRACE) ? tracing : null;
            return true;
        }
        ExtendedBlockStorage section = data.chunk.getBlockStorageArray()[spot / PER_SECTION];
        if (section == null || section.isEmpty()) {
            spot -= spot % PER_SECTION + 1;
            return true;
        }
        return lookThroughRow();
    }

    /** To the end of this row or to the first spot at which it has to search. */
    private boolean lookThroughRow() {
        for (int end = spot - spot % ROW; spot >= end; spot--) {
            if (canBeLeak()) {
                return search();
            }
            foundHere = 0;
        }
        return true;
    }

    /** What does not move does not run out either. */
    private boolean canBeLeak() {
        FlowingLiquid liquid = here();
        return liquid != null && liquid.needsSeal
            && flow.switches.isRunning(liquid)
            && flow.canMove(liquid, data.worldX(spot), ChunkData.y(spot), data.worldZ(spot));
    }

    private FlowingLiquid here() {
        return data.liquidAt(ChunkData.x(spot), ChunkData.y(spot), ChunkData.z(spot));
    }

    /** That takes time, afterwards only the clock counts again. */
    private boolean search() {
        if (!flow.clock.hasTimeFor(duration)) {
            return false;
        }
        long start = flow.clock.now();
        boolean hasClosed = close();
        // The next one probably takes at most this long
        duration = Math.max(flow.clock.now() - start, duration);
        if (hasClosed && foundHere < MAX_HERE) {
            // Maybe several leaks run together here, so once again at once
            foundHere++;
        } else {
            foundHere = 0;
            spot--;
        }
        return true;
    }

    /** @return whether a leak has just closed */
    private boolean close() {
        int x = data.worldX(spot);
        int y = ChunkData.y(spot);
        int z = data.worldZ(spot);
        FlowWorld view = flow.view(here());
        int needed = rules.search(view, x, y, z);
        if (needed == LeakRules.TOO_WIDE) {
            orders.counter()
                .addTooWide(x, y, z);
        }
        int placed = 0;
        for (int i = 0; i < needed; i++) {
            placed += place(rules.x(i), rules.y(i), rules.z(i)) ? 1 : 0;
        }
        orders.counter()
            .addBlocks(placed);
        if (placed > 0) {
            tracing = view;
            onClosed.run();
        }
        return placed > 0;
    }

    private boolean place(int x, int y, int z) {
        return flow.place(x, y, z, SealMaterial.at(flow.world, x, y, z));
    }
}
