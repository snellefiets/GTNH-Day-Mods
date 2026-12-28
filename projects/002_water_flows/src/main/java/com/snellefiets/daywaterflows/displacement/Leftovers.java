package com.snellefiets.daywaterflows.displacement;

import net.minecraft.init.Blocks;

import com.snellefiets.daywaterflows.config.DisplacementConfig;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowWorld;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

/**
 * Liquid that has no room in the world right now. It stays noted at the place where it last was, and is saved with the
 * chunk. As soon as there is room there, right beside it or above it, it comes back.
 */
public final class Leftovers {

    private static final boolean MAY_RISE = true;
    private static final boolean NOT_FROZEN = false;

    private final LiquidFlow flow;
    private final RoomSearch roomSearch = new RoomSearch(DisplacementConfig.searchLimit);
    private final JustDisplaced displaced = new JustDisplaced();
    private final WaitingLeftovers waiting;

    public Leftovers(LiquidFlow flow) {
        this.flow = flow;
        waiting = new WaitingLeftovers(flow.switches::isRunning, flow.clock::isUp);
    }

    public void chunkLoaded(ChunkData data) {
        if (!data.leftovers.isEmpty()) {
            waiting.add(data);
        }
    }

    /** They are noted in the chunk. After the next loading it is their turn again. */
    public void chunkUnloaded(ChunkData data) {
        displaced.forget(data);
        waiting.forget(data);
    }

    public void switchOver() {
        waiting.switchOver();
    }

    // Remembering and removing ----------------------------------------------------------------

    void displace(Displaced entry) {
        displaced.add(entry);
    }

    void placed(FlowingLiquid liquid, int x, int y, int z) {
        ChunkData data = displaced.isEmpty() ? null : flow.chunk(x >> 4, z >> 4);
        if (data != null) {
            int steps = FlowingLiquid.steps(data.chunk.getBlockMetadata(x & 15, y, z & 15));
            displaced.placed(new LeftoverSpot(data, liquid, ChunkData.spot(x, y, z)), steps);
        }
    }

    /**
     * For a block that is disappearing right now: its contents look for room at the end of the tick, first exactly
     * here. At that very moment nobody may place anything here yet.
     *
     * @return {@code false} if this chunk does not belong to it. Then nothing is noted
     */
    public boolean remember(FlowingLiquid liquid, int x, int y, int z, int steps) {
        ChunkData data = flow.chunk(x >> 4, z >> 4);
        if (data == null) {
            return false;
        }
        LeftoverSpot place = new LeftoverSpot(data, liquid, ChunkData.spot(x, y, z));
        displaced.add(new Displaced(place, steps, Displaced.NOTHING_BEFORE, NOT_FROZEN));
        return true;
    }

    /** For other mods: this amount should go into the world here, at the place itself or near it. */
    public void release(FlowingLiquid liquid, int x, int y, int z, int steps) {
        int remaining = roomSearch.spread(flow.view(liquid), x, y, z, steps, MAY_RISE);
        if (remaining > 0) {
            ChunkData data = flow.chunk(x >> 4, z >> 4);
            LeftoverSpot place = new LeftoverSpot(data, liquid, ChunkData.spot(x, y, z));
            place.change(remaining);
            place.setMayRise(MAY_RISE);
            waiting.add(data);
        }
    }

    /**
     * For buckets: the contents should go into the world here, but only if everything finds room.
     *
     * @return {@code false} if not. Then nothing has changed
     */
    public boolean pourAll(FlowingLiquid liquid, int x, int y, int z, int steps) {
        if (!roomSearch.fits(flow.view(liquid), x, y, z, steps)) {
            return false;
        }
        release(liquid, x, y, z, steps);
        return true;
    }

    // Back into the world ---------------------------------------------------------------------

    /** What was displaced in this tick. If the time is not enough, the rest of it has its turn in the next one. */
    public void findFirstRoom() {
        for (Displaced entry : displaced.endTick()) {
            thaw(entry);
            checkIfFilled(entry.place);
        }
        while (displaced.isSearching() && !flow.clock.isUp()) {
            release(displaced.next());
        }
    }

    /** Thawing would give a full block. So partial liquid must not freeze in the first place. */
    private void thaw(Displaced entry) {
        LeftoverSpot place = entry.place;
        if (entry.isFrozen && LiquidReplacement.isIce(flow.world.getBlock(place.x(), place.y(), place.z()))) {
            flow.blocks.set(place.x(), place.y(), place.z(), Blocks.air);
        }
    }

    /** If there is already a full block here again, a device placed it. Then nothing rises above it. */
    private void checkIfFilled(LeftoverSpot place) {
        int level = flow.view(place.liquid)
            .level(place.x(), place.y(), place.z());
        place.setMayRise(level != IRuleWorld.FULL);
    }

    /** Checks for all that have no room yet whether there is some by now. */
    public void lookAgain() {
        waiting.tick(place -> {
            FlowWorld view = flow.view(place.liquid);
            if (RoomSearch.hasRoom(view, place.x(), place.y(), place.z(), place.mayRise())) {
                release(place);
            }
        });
    }

    private void release(LeftoverSpot place) {
        int steps = place.steps();
        if (steps == 0) {
            return;
        }
        int remaining = roomSearch
            .spread(flow.view(place.liquid), place.x(), place.y(), place.z(), steps, place.mayRise());
        place.change(remaining - steps);
        if (remaining > 0) {
            waiting.add(place.data);
        }
    }
}
