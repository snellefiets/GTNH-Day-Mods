package com.snellefiets.daylift.platform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.world.ChunkCoordIntPair;

import org.junit.jupiter.api.Test;

/** What stays loaded during a ride. */
class NeededChunksTest {

    private static final ChunkCoordIntPair HERE = new ChunkCoordIntPair(-3, 7);
    private static final ChunkCoordIntPair POWER_UNIT = new ChunkCoordIntPair(40, 40);

    private final NeededChunks needed = new NeededChunks();

    /** A player there sees it coming, and nobody falls out of the world beside it. */
    @Test
    void theSurroundingsOfThePlatform() {
        needed.moveTo(HERE);
        Set<ChunkCoordIntPair> all = needed.all();
        assertEquals(9, all.size());
        for (int x = -4; x <= -2; x++) for (int z = 6; z <= 8; z++) {
            assertTrue(all.contains(new ChunkCoordIntPair(x, z)), x + " " + z);
        }
        assertTrue(needed.isIn(new ChunkCoordIntPair(-3, 7)));
        assertFalse(needed.isIn(POWER_UNIT));
    }

    @Test
    void powerUnitsAndTargetTheWholeTime() {
        needed.setAlways(Arrays.asList(POWER_UNIT, HERE));
        needed.moveTo(HERE);
        assertEquals(
            10,
            needed.all()
                .size());
        needed.moveTo(new ChunkCoordIntPair(39, 40));
        assertEquals(new HashSet<>(Arrays.asList(POWER_UNIT, HERE)), needed.always());
        // The power unit is one of the surroundings now, the start is still needed
        assertEquals(
            10,
            needed.all()
                .size());
        assertTrue(
            needed.all()
                .contains(HERE));
        needed.setAlways(Collections.emptyList());
        assertFalse(
            needed.all()
                .contains(HERE));
    }

    @Test
    void fiveSecondsLonger() {
        assertTrue(needed.isTimeOver());
        needed.keep();
        for (int i = 0; i < NeededChunks.TICKS_AFTER_STOPPING - 1; i++) {
            needed.countDown();
            assertFalse(needed.isTimeOver());
        }
        needed.countDown();
        assertTrue(needed.isTimeOver());
    }
}
