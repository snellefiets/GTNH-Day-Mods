package com.snellefiets.daywaterflows.sealing;

import java.util.function.BooleanSupplier;

import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.ISealing;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

/** Everything that gets sealed: each chunk once before it flows there, and on command those where it already does. */
public final class Sealing implements ISealing {

    public final LeakSealer leaks;
    private final ChunkSealer chunks;

    /**
     * @param everyone   hears about everything nobody has asked for
     * @param isAnyThere is somebody in the world who can hear it?
     */
    public Sealing(LiquidFlow flow, SealingListener everyone, BooleanSupplier isAnyThere) {
        leaks = new LeakSealer(flow, everyone, isAnyThere);
        chunks = new ChunkSealer(flow, leaks);
        flow.sealWith(this);
    }

    public void chunkLoaded(ChunkData added) {
        chunks.chunkLoaded(added);
        leaks.chunkLoaded(added);
    }

    public void chunkUnloaded(ChunkData gone) {
        chunks.chunkUnloaded(gone);
        leaks.chunkUnloaded(gone);
    }

    /** Something else is running now than before. */
    public void switchOver() {
        chunks.switchOver();
        leaks.switchOver();
    }

    /** As often as there is time. Leaks only when there is nothing more to seal for the first time. */
    public void tick() {
        chunks.tick();
        if (chunks.isIdle()) {
            leaks.tick();
        }
    }

    @Override
    public boolean holdsBack(FlowingLiquid liquid, ChunkData data) {
        return leaks.holdsBack(liquid, data);
    }

    @Override
    public boolean bordersOn(int x, int z) {
        return chunks.bordersOn(x, z);
    }

    @Override
    public void changed(ChunkData data, int spot) {
        chunks.changed(data, spot);
    }
}
