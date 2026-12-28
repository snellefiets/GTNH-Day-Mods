package com.snellefiets.daywaterflows.sealing;

import java.util.function.Predicate;

import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.WorldFlowState;

/** How far a chunk has got with the orders for the whole world, and what has to stand still in it until then. */
final class SealingProgress {

    private final WorldFlowState state;
    private final Predicate<FlowingLiquid> isRunning;

    SealingProgress(WorldFlowState state, Predicate<FlowingLiquid> isRunning) {
        this.state = state;
        this.isRunning = isRunning;
    }

    /** Is there anything at all to seal that is running right now? */
    boolean canSeal() {
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            if (liquid.needsSeal && isRunning.test(liquid)) {
                return true;
            }
        }
        return false;
    }

    /** Does the chunk still have a turn ahead of it? */
    boolean isDue(ChunkData data) {
        if (data.sealNumber() < state.sealNumber()) {
            return true;
        }
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            if (data.isSealMissing(liquid) && isRunning.test(liquid)) {
                return true;
            }
        }
        return false;
    }

    boolean holdsBack(FlowingLiquid liquid, ChunkData data) {
        return liquid.needsSeal && isRunning.test(liquid)
            && (data.sealNumber() < state.waitsUntil() || data.isSealMissing(liquid));
    }

    /** Does it hold back anything here that would run otherwise? */
    boolean holdsBackAny(ChunkData data) {
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            if (holdsBack(liquid, data)) {
                return true;
            }
        }
        return false;
    }

    /** The chunk is sealed for the first time right now. With that it has earlier orders behind it. */
    void sealedFirstTime(ChunkData data) {
        data.setSealNumber(state.sealNumber());
    }

    /**
     * The chunk has had its turn. Nobody has looked for the leaks of what stands still right now. If everything had to
     * wait for that, this liquid still has to.
     */
    void lookedThrough(ChunkData data) {
        boolean hadToWait = data.sealNumber() < state.waitsUntil();
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            boolean stands = liquid.needsSeal && data.isReady(liquid) && !isRunning.test(liquid);
            data.setSealMissing(liquid, stands && (hadToWait || data.isSealMissing(liquid)));
        }
        data.setSealNumber(state.sealNumber());
    }
}
