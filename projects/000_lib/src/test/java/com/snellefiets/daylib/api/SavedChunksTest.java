package com.snellefiets.daylib.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.ChunkCoordIntPair;

import org.junit.jupiter.api.Test;

/** One chunk is loaded, one only saved, and at the third spot there is no land yet. */
class SavedChunksTest {

    private static final ChunkCoordIntPair LOADED = new ChunkCoordIntPair(0, 0);
    private static final ChunkCoordIntPair SAVED = new ChunkCoordIntPair(3, -2);
    private static final ChunkCoordIntPair NO_LAND = new ChunkCoordIntPair(9, 9);

    private final TestChunks chunks = TestChunks.of(LOADED, SAVED);

    @Test
    void savedLandExistsWithoutBeingLoaded() {
        assertTrue(SavedChunks.exists(chunks.world, LOADED));
        assertTrue(SavedChunks.exists(chunks.world, SAVED));
        assertFalse(SavedChunks.exists(chunks.world, NO_LAND));
        assertFalse(SavedChunks.isLoaded(chunks.world, SAVED));
    }

    @Test
    void neverCreatesNewLand() {
        assertFalse(SavedChunks.load(chunks.world, NO_LAND));
        assertTrue(SavedChunks.load(chunks.world, LOADED));
        assertTrue(SavedChunks.load(chunks.world, SAVED));
        assertEquals(Collections.singletonList(SAVED), chunks.loadedNow);
    }

    @Test
    void withoutFilesToAskOnlyLoadedLandExists() {
        chunks.world.theChunkProviderServer.currentChunkLoader = null;
        assertFalse(SavedChunks.canAskFor(chunks.world));
        assertTrue(SavedChunks.exists(chunks.world, LOADED));
        assertFalse(SavedChunks.load(chunks.world, SAVED));
    }

    /** Whoever loads one for a moment must not take it for one that he can count on. */
    @Test
    void loadedForAMomentDoesNotStay() {
        assertFalse(SavedChunks.staysLoaded(chunks.world, LOADED));
        chunks.seenByAPlayer = true;
        assertTrue(SavedChunks.staysLoaded(chunks.world, LOADED));
        assertFalse(SavedChunks.staysLoaded(chunks.world, SAVED));
        chunks.seenByAPlayer = false;
        chunks.heldByATicket = true;
        assertTrue(SavedChunks.staysLoaded(chunks.world, LOADED));
    }

    @Test
    void theSpawnStaysLoaded() {
        int center = 8;
        for (int distance : new int[] { -128, 0, 128 }) {
            chunks.spawn = new ChunkCoordinates(center + distance, 64, center);
            assertTrue(SavedChunks.staysLoaded(chunks.world, LOADED), "x " + distance);
            chunks.spawn = new ChunkCoordinates(center, 64, center + distance);
            assertTrue(SavedChunks.staysLoaded(chunks.world, LOADED), "z " + distance);
        }
        chunks.spawn = new ChunkCoordinates(center + 129, 64, center);
        assertFalse(SavedChunks.staysLoaded(chunks.world, LOADED));
        chunks.spawn = new ChunkCoordinates(center, 64, center - 129);
        assertFalse(SavedChunks.staysLoaded(chunks.world, LOADED));
    }

    @Test
    void releasesOnlyWhatNobodyNeeds() {
        assertFalse(SavedChunks.release(chunks.world, SAVED));
        assertTrue(SavedChunks.release(chunks.world, LOADED));
        assertEquals(Collections.singletonList(LOADED), chunks.unloaded);
        chunks.seenByAPlayer = true;
        assertFalse(SavedChunks.release(chunks.world, LOADED));
        chunks.seenByAPlayer = false;
        chunks.heldByATicket = true;
        assertFalse(SavedChunks.release(chunks.world, LOADED));
        assertEquals(1, chunks.unloaded.size());
    }
}
