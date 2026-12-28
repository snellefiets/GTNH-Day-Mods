package com.snellefiets.daywaterflows.sealing;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowFixtures;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.WorldFlowSettings;
import com.snellefiets.daywaterflows.flow.WorldFlowState;

class SealingProgressTest {

    private static final FlowingLiquid WATER = FlowFixtures.liquid(0, "water", true);
    private static final FlowingLiquid CREOSOTE = FlowFixtures.liquid(1, "creosote", true);
    private static final FlowingLiquid OIL = FlowFixtures.liquid(2, "oil", false);

    private final Set<FlowingLiquid> running = new HashSet<>();
    private final WorldFlowState state = new WorldFlowState("test");
    private final SealingProgress progress = new SealingProgress(state, running::contains);
    private ChunkData data;

    @BeforeEach
    void everythingIsReady() {
        FlowFixtures.setLiquids(WATER, CREOSOTE, OIL);
        state.choose(WorldFlowSettings.preset());
        data = FlowFixtures.ready();
    }

    private void run(FlowingLiquid... liquids) {
        running.clear();
        running.addAll(Arrays.asList(liquids));
    }

    @Test
    void onlyWhatRunsAndGetsSealedCanBeSealed() {
        assertFalse(progress.canSeal());
        run(OIL);
        assertFalse(progress.canSeal());
        run(OIL, CREOSOTE);
        assertTrue(progress.canSeal());
    }

    @Test
    void untilItHasHadItsTurnItStandsStill() {
        run(WATER, OIL);
        assertFalse(progress.isDue(data) || progress.holdsBackAny(data));
        state.raiseAndWait();
        assertTrue(progress.isDue(data) && progress.holdsBack(WATER, data) && progress.holdsBackAny(data));
        assertFalse(progress.holdsBack(OIL, data));
        progress.lookedThrough(data);
        assertFalse(progress.isDue(data) || progress.holdsBackAny(data));
    }

    @Test
    void afterACommandItFlowsOnUntilItsTurn() {
        run(WATER);
        state.raiseSealNumber();
        assertTrue(progress.isDue(data));
        assertFalse(progress.holdsBackAny(data));
    }

    /** Only the creosote was running when the leaks were looked for. */
    @Test
    void whatWasStandingStillHasToWaitForItsOwnTurn() {
        run(CREOSOTE);
        state.raiseAndWait();
        progress.lookedThrough(data);
        assertFalse(progress.isDue(data) || progress.holdsBackAny(data));
        run(CREOSOTE, WATER);
        for (ChunkData there : new ChunkData[] { data, FlowFixtures.savedAndLoaded(data) }) {
            assertTrue(progress.isDue(there) && progress.holdsBack(WATER, there));
            assertFalse(progress.holdsBack(CREOSOTE, there));
            progress.lookedThrough(there);
            assertFalse(progress.isDue(there) || progress.holdsBackAny(there));
        }
    }

    /** Another look at the same chunk does not make it forget that. */
    @Test
    void itStaysMissingUntilItRuns() {
        run(CREOSOTE);
        state.raiseAndWait();
        progress.lookedThrough(data);
        progress.lookedThrough(data);
        state.raiseSealNumber();
        progress.lookedThrough(data);
        run(WATER);
        assertTrue(progress.holdsBack(WATER, data));
    }

    @Test
    void afterACommandNothingHasToWait() {
        run(CREOSOTE);
        state.raiseSealNumber();
        progress.lookedThrough(data);
        run(CREOSOTE, WATER);
        assertFalse(progress.isDue(data) || progress.holdsBackAny(data));
    }

    /** There the water is sealed for the first time as soon as it runs, and that closes everything. */
    @Test
    void whatWasNeverSealedHereIsNotMissing() {
        ChunkData onlyCreosote = FlowFixtures.ready(CREOSOTE);
        run(CREOSOTE);
        state.raiseAndWait();
        progress.lookedThrough(onlyCreosote);
        assertFalse(onlyCreosote.isSealMissing(WATER));
    }

    @Test
    void aNewChunkHasEarlierOrdersBehindIt() {
        run(WATER);
        state.raiseAndWait();
        progress.sealedFirstTime(data);
        assertFalse(progress.isDue(data) || progress.holdsBackAny(data));
    }
}
