package com.snellefiets.daywaterflows.sealing;

import java.util.function.BooleanSupplier;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import com.snellefiets.daywaterflows.config.SealingConfig;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.LiquidFlow;
import com.snellefiets.daywaterflows.flow.WorldFlowSettings;

/**
 * On command looks through chunks in which it is already flowing and closes the leaks out of which a lake is draining
 * right now. Only places blocks and never takes liquid away: What is in the way gives way as before any other block.
 */
public final class LeakSealer {

    /** This many ticks later it asks again whether someone can get a turn. */
    private static final int PAUSE = 20;
    /** This many ticks a player has after the start until the chunks around them are loaded. */
    private static final int WORLD_ARRIVES = 200;
    /**
     * This many ticks after the last leak what had run out has spread. If a lake is still draining below then, it has a
     * leak itself.
     */
    static final int SETTLED = 1000;
    public static final int SECOND_LOOK_SECONDS = SETTLED / 20;

    private final LiquidFlow flow;
    private final SealingListener everyone;
    private final BooleanSupplier isAnyThere;
    private final SealingQueue queue;
    private final SealingOrders orders = new SealingOrders();
    private final SealingProgress progress;
    private final LeakScan scan;

    private int pause;
    /** This many ticks ago a leak closed. */
    private int sinceLeak;
    /** This many ticks it still keeps collecting before it reports. */
    private int patience;

    LeakSealer(LiquidFlow flow, SealingListener everyone, BooleanSupplier isAnyThere) {
        this.flow = flow;
        this.everyone = everyone;
        this.isAnyThere = isAnyThere;
        progress = new SealingProgress(flow.state, flow.switches::isRunning);
        queue = new SealingQueue(
            flow.loaded,
            SealingConfig.rings,
            flow::toNearestPlayer,
            this::isMeant,
            there -> flow.isGenerated(there) && hasReadyNeighbors(there));
        scan = new LeakScan(flow, orders, () -> sinceLeak = 0);
    }

    // Commands --------------------------------------------------------------------------------

    /** Is there anything at all to seal that is running right now? */
    public boolean canSeal() {
        return progress.canSeal();
    }

    /**
     * Everything around this chunk. If a command is still running, both count together.
     *
     * @return this many chunks there are
     */
    public int seal(int chunkX, int chunkZ, int radius, SealingListener answer) {
        for (int x = chunkX - radius; x <= chunkX + radius; x++) {
            for (int z = chunkZ - radius; z <= chunkZ + radius; z++) {
                want(flow.chunk(x, z));
            }
        }
        beginWith(answer);
        return orders.wantedCount();
    }

    private void want(ChunkData there) {
        if (there != null && flow.switches.flowsIn(there)) {
            orders.want(there);
        } else {
            orders.skip();
        }
    }

    /**
     * Everything that was ever loaded. What is not loaded right now gets its turn the next time it is loaded.
     *
     * @return this many chunks are loaded right now
     */
    public int sealAll(SealingListener answer) {
        flow.state.raiseSealNumber();
        beginWith(answer);
        return queue.count();
    }

    /**
     * Is everything in this world to be sealed first? Then from now on every chunk that has not had its turn yet stands
     * still. If nothing that gets sealed is running right now, the job stays waiting.
     *
     * @return whether the job has begun
     */
    public boolean beginJob() {
        WorldFlowSettings settings = flow.state.settings();
        if (settings == null || !settings.reseal || !canSeal()) {
            return false;
        }
        flow.state.raiseAndWait();
        beginWith(everyone);
        patience = WORLD_ARRIVES;
        return true;
    }

    private void beginWith(SealingListener answer) {
        orders.answerTo(answer);
        patience = 0;
        pause = 0;
        queue.switchOver();
    }

    /** Is this liquid still standing still here? The chunk does not count as a wall for that. */
    boolean holdsBack(FlowingLiquid liquid, ChunkData there) {
        return progress.holdsBack(liquid, there);
    }

    /** Is anything still standing still here that would run otherwise? */
    public boolean holdsBack(ChunkData there) {
        return progress.holdsBackAny(there);
    }

    // Events ----------------------------------------------------------------------------------

    void chunkLoaded(ChunkData added) {
        queue.loaded(added);
        pause = 0;
    }

    void chunkUnloaded(ChunkData gone) {
        queue.unloaded(gone);
        ChunkData current = scan.chunk();
        if (current != null && Math.abs(current.chunk.xPosition - gone.chunk.xPosition) <= 1
            && Math.abs(current.chunk.zPosition - gone.chunk.zPosition) <= 1) {
            // If everything comes back, it starts over
            scan.stop();
        }
        orders.unloaded(gone);
    }

    /** Something may flow here from now on. If an order was waiting for that, the chunk can get its turn. */
    void chunkReady(ChunkData there) {
        queue.enqueue(there);
    }

    void sealedFirstTime(ChunkData added) {
        progress.sealedFirstTime(added);
    }

    void switchOver() {
        scan.stop();
        pause = 0;
        queue.switchOver();
    }

    // Whose turn it is ------------------------------------------------------------------------

    /**
     * As long as what gets sealed is standing still, nobody gets a turn. Otherwise it would be done without anyone
     * having looked.
     */
    private boolean isMeant(ChunkData there) {
        return canSeal() && flow.switches.flowsIn(there) && (isOrdered(there) || orders.isSecondLook(there));
    }

    private boolean isOrdered(ChunkData there) {
        return orders.isWanted(there) || progress.isDue(there);
    }

    /** As long as a neighbor is not sealed yet, the leak would look like a wall there. */
    private boolean hasReadyNeighbors(ChunkData there) {
        return flow.loaded.allAround(there, 1, neighbor -> !flow.switches.isMissingIn(neighbor));
    }

    // Work ------------------------------------------------------------------------------------

    /** Comes once in every tick, then {@link #tick} as often as there is time. */
    public void countTick() {
        scan.beginTick();
        if (patience > 0 && isAnyThere.getAsBoolean()) {
            patience--;
        }
        if (++sinceLeak == SETTLED) {
            lookBelow();
        }
    }

    private void lookBelow() {
        for (long pos : scan.forgetSpill()) {
            ChunkData there = flow.chunk(CoordinatePacker.unpackX(pos), CoordinatePacker.unpackZ(pos));
            if (there != null && there != scan.chunk()) {
                orders.lookAgain(there);
                queue.enqueue(there);
            }
        }
        orders.beginSecondLook();
        pause = 0;
    }

    void tick() {
        if (pause > 0) {
            pause--;
            return;
        }
        scan.goOn();
        boolean goesOn = true;
        while (goesOn && !flow.clock.isUp()) {
            goesOn = scan.isIdle() ? begin() : advance();
        }
    }

    /** @return {@code false} if nobody can get a turn right now */
    private boolean begin() {
        ChunkData next = queue.take();
        if (next != null) {
            scan.begin(next);
            return true;
        }
        pause = PAUSE;
        if (patience == 0) {
            orders.finish();
            scan.beginPass();
        }
        return false;
    }

    /** @return {@code false} if it only goes on in the next tick */
    private boolean advance() {
        boolean goesOn = scan.advance();
        if (scan.isThrough()) {
            finishChunk(scan.chunk());
            scan.stop();
        }
        return goesOn;
    }

    private void finishChunk(ChunkData done) {
        if (isOrdered(done)) {
            orders.counter()
                .addChunk();
        }
        orders.done(done);
        progress.lookedThrough(done);
    }
}
