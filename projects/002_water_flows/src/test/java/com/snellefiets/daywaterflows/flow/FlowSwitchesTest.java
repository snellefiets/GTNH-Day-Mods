package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.config.SwitchConfig;

/** Main switch and single switches. There is no config file in the test. */
class FlowSwitchesTest {

    private static final FlowingLiquid WATER = new FlowingLiquid(0, "water", null, null, () -> 5, true);
    private static final FlowingLiquid CREOSOTE = new FlowingLiquid(1, "creosote", null, null, () -> 7, false);

    @BeforeEach
    void both() {
        FlowingLiquids.set(WATER, CREOSOTE);
        set(false);
    }

    @AfterEach
    void onlyWater() {
        FlowingLiquids.set(WATER);
        set(false);
    }

    private static void set(boolean paused, String... off) {
        SwitchConfig.paused = paused;
        SwitchConfig.off = off;
    }

    private static String running() {
        FlowSwitches switches = new FlowSwitches();
        return (switches.isRunning(WATER) ? "water " : "") + (switches.isRunning(CREOSOTE) ? "creosote " : "")
            + (switches.isAllStopped() ? "nothing" : "");
    }

    /** Main switch and single switch in all four combinations. */
    @Test
    void allPositions() {
        assertEquals("water creosote ", running());
        set(false, "water");
        assertEquals("creosote ", running());
        set(false, "creosote");
        assertEquals("water ", running());
        set(false, "creosote", "water");
        assertEquals("nothing", running());
        for (String[] off : new String[][] { {}, { "water" }, { "creosote" }, { "water", "creosote" } }) {
            set(true, off);
            assertEquals("nothing", running());
        }
    }

    /** The main switch changes no single switch. Afterwards what was set holds again. */
    @Test
    void mainSwitchLeavesTheSingleOnesAlone() {
        set(false, "water");
        SwitchConfig.paused = true;
        assertTrue(FlowSwitches.isPaused());
        assertFalse(FlowSwitches.isSwitchedOn(WATER));
        assertTrue(FlowSwitches.isSwitchedOn(CREOSOTE));
        assertEquals("nothing", running());
        SwitchConfig.paused = false;
        assertEquals("creosote ", running());
    }

    @Test
    void unknownNamesHaveNoEffectAndStay() {
        set(false, "oil", "", " Water ");
        assertEquals("creosote ", running());
        SwitchConfig.off = WorldFlowSettings.preset()
            .with(WATER, true)
            .off();
        assertArrayEquals(new String[] { "oil", "" }, SwitchConfig.off);
        assertEquals("water creosote ", running());
    }

    /** Water is switched off by hand, then creosote is newly added to the list. */
    @Test
    void aNewOneIsOn() {
        FlowingLiquids.set(WATER);
        set(false, "water");
        assertTrue(new FlowSwitches().isAllStopped());
        FlowingLiquids.set(WATER, CREOSOTE);
        assertEquals("creosote ", running());
    }

    @Test
    void switchingTwiceIsLikeOnce() {
        WorldFlowSettings settings = WorldFlowSettings.preset()
            .with(CREOSOTE, false)
            .with(CREOSOTE, false);
        assertArrayEquals(new String[] { "creosote" }, settings.off());
        settings = settings.with(WATER, false);
        assertArrayEquals(new String[] { "creosote", "water" }, settings.off());
        settings = settings.with(CREOSOTE, true)
            .with(CREOSOTE, true);
        assertArrayEquals(new String[] { "water" }, settings.off());
    }

    /** A tick only notices something if something else is really running than before. */
    @Test
    void takesEffectOnlyInTheNextTick() {
        FlowSwitches switches = new FlowSwitches();
        assertFalse(switches.refresh());
        set(false, "water");
        assertTrue(switches.isRunning(WATER));
        assertTrue(switches.refresh());
        assertFalse(switches.isRunning(WATER));
        assertFalse(switches.refresh());
        // The same position, newly read from the file
        set(false, "water");
        assertFalse(switches.refresh());
        set(true, "water", "creosote");
        assertTrue(switches.refresh());
        set(false, "water", "creosote");
        assertFalse(switches.refresh());
    }

    /** Both on "no": Then the mod calculates nothing at all. */
    @Test
    void emptyList() {
        FlowingLiquids.set();
        FlowSwitches switches = new FlowSwitches();
        assertTrue(switches.isAllStopped());
        ChunkData data = new ChunkData();
        assertFalse(switches.isMissingIn(data));
        assertFalse(switches.flowsIn(data));
        assertFalse(switches.refresh());
    }

    /** What stands still while sealing is still missing afterwards. Switched on, only that gets a turn. */
    @Test
    void eachBecomesReadyOnItsOwn() {
        ChunkData data = new ChunkData();
        set(false, "water");
        FlowSwitches switches = new FlowSwitches();
        assertTrue(switches.isMissingIn(data));
        assertFalse(switches.flowsIn(data));
        switches.markReady(data);
        assertTrue(data.isReady(CREOSOTE));
        assertFalse(data.isReady(WATER));
        assertFalse(data.isReady());
        assertFalse(switches.isMissingIn(data));
        assertTrue(switches.flowsIn(data));

        ChunkDataReader reader = new ChunkDataReader(ChunkDataFile.write(data));
        ChunkData loaded = reader.data;
        assertTrue(loaded.isReady(CREOSOTE));
        assertFalse(loaded.isReady(WATER));
        assertFalse(reader.hasUnknownLiquid());

        set(false, "creosote");
        switches.refresh();
        assertTrue(switches.isMissingIn(data));
        assertFalse(switches.flowsIn(data));
        switches.markReady(data);
        assertTrue(data.isReady());
        set(true);
        switches.refresh();
        assertFalse(switches.isMissingIn(data));
        assertFalse(switches.flowsIn(data));
    }
}
