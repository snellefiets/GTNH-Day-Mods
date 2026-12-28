package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Two chunks side by side, and in the left one someone has waited. */
class ChunkBordersTest {

    private static final FlowingLiquid WATER = new FlowingLiquid(0, "water", null, null, () -> 5, true);
    private static final FlowingLiquid CREOSOTE = new FlowingLiquid(1, "creosote", null, null, () -> 7, false);
    private static final int WEST = 0;
    private static final int EAST = 1;
    private static final int WHOLE = 2 * ChunkBorders.SECTIONS;

    private final ChunkData left = new ChunkData();
    private final ChunkData right = new ChunkData();
    private final List<String> woken = new ArrayList<>();
    /** This many pieces still fit into this tick. */
    private int time;
    private final ChunkBorders borders = new ChunkBorders(
        (data, side, section) -> woken.add((data == left ? "left " : "right ") + side + " " + section),
        () -> time-- == 0);

    @BeforeEach
    void waitedAtTheEdge() {
        FlowingLiquids.set(WATER, CREOSOTE);
        left.waitAt(EAST);
        left.markReady();
        right.markReady();
    }

    private void tick(int pieces) {
        time = pieces;
        borders.tick();
    }

    @Test
    void everyPieceGetsOneTurnAndOnlyThenNobodyWaits() {
        borders.open(left, EAST, right);
        for (int tick = 1; tick * 5 < WHOLE; tick++) {
            tick(5);
            assertEquals(tick * 5, woken.size());
            assertTrue(left.isWaitingAt(EAST));
        }
        tick(5);
        assertEquals(WHOLE, woken.size());
        assertEquals(WHOLE, new HashSet<>(woken).size());
        for (int section = 0; section < ChunkBorders.SECTIONS; section++) {
            assertTrue(woken.contains("left " + EAST + " " + section));
            assertTrue(woken.contains("right " + WEST + " " + section));
        }
        assertFalse(left.isWaitingAt(EAST));
        tick(5);
        assertEquals(WHOLE, woken.size());
    }

    @Test
    void someoneMayHaveWaitedOnTheOtherSideToo() {
        right.waitAt(WEST);
        borders.open(left, EAST, right);
        tick(WHOLE);
        assertFalse(left.isWaitingAt(EAST));
        assertFalse(right.isWaitingAt(WEST));
    }

    /**
     * The creosote is standing still, so the chunk is not free for it. When the time comes, someone has to know of it.
     */
    @Test
    void ifSomethingIsStillMissingItStaysMarked() {
        ChunkData half = new ChunkData();
        half.markReady(1);
        borders.open(left, EAST, half);
        tick(WHOLE + 1);
        assertEquals(WHOLE, woken.size());
        assertTrue(left.isWaitingAt(EAST));
    }

    @Test
    void unloadingStopsAndStaysMarked() {
        for (ChunkData gone : new ChunkData[] { left, right }) {
            woken.clear();
            borders.open(left, EAST, right);
            tick(3);
            borders.forget(gone);
            tick(WHOLE);
            assertEquals(3, woken.size());
            assertTrue(left.isWaitingAt(EAST));
        }
    }

    /** No matter from which side. */
    @Test
    void openingAgainStartsOver() {
        borders.open(left, EAST, right);
        tick(7);
        woken.clear();
        borders.open(right, WEST, left);
        tick(3 * WHOLE);
        assertEquals(WHOLE, woken.size());
        assertEquals(WHOLE, new HashSet<>(woken).size());
        assertFalse(left.isWaitingAt(EAST));
    }

    @Test
    void anotherBorderOfTheSameChunkStaysIncluded() {
        ChunkData above = new ChunkData();
        above.markReady();
        left.waitAt(2);
        borders.open(left, EAST, right);
        borders.open(left, 2, above);
        tick(2 * WHOLE);
        assertEquals(2 * WHOLE, woken.size());
        assertFalse(left.isWaitingAt(EAST) || left.isWaitingAt(2));
    }
}
