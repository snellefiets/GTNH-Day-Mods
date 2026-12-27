package com.snellefiets.daylift.track;

import static com.snellefiets.daylift.track.TrackKit.stopPoint;
import static net.minecraftforge.common.util.ForgeDirection.EAST;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.world.ChunkCoordIntPair;

import org.junit.jupiter.api.Test;

/** Which platforms count while their chunk is not loaded. */
class DistantPlatformsTest {

    private static final ChunkCoordIntPair WEST_CHUNK = new ChunkCoordIntPair(0, 0);
    private static final ChunkCoordIntPair EAST_CHUNK = new ChunkCoordIntPair(1, 0);
    private static final UUID PLATFORM = new UUID(0, 1);

    private final Set<ChunkCoordIntPair> loaded = new HashSet<>();
    private final DistantPlatforms platforms = new DistantPlatforms(loaded::contains);
    /** Through both chunks. */
    private final Track track = new TrackKit().row(0, 0, 0, UP, EAST, 32)
        .trackAt(0, 0, 0);

    private static Map<UUID, StopPoint> at(int x) {
        return new HashMap<>(Collections.singletonMap(PLATFORM, stopPoint(x, 0, 0, UP)));
    }

    @Test
    void countsWhileItsChunkIsAway() {
        platforms.chunkUnloaded(WEST_CHUNK, at(3));
        assertEquals(Collections.singleton(PLATFORM), platforms.on(track));
        assertEquals(Collections.singleton(WEST_CHUNK), platforms.chunksWithOneOn(track));
        // Then the platform itself is in the world again
        loaded.add(WEST_CHUNK);
        assertEquals(Collections.emptySet(), platforms.on(track));
    }

    @Test
    void onAnotherTrackItDoesNotCount() {
        platforms.chunkUnloaded(WEST_CHUNK, Collections.singletonMap(PLATFORM, stopPoint(3, 7, 0, UP)));
        assertEquals(Collections.emptySet(), platforms.on(track));
    }

    @Test
    void movedToTheOtherChunk() {
        platforms.chunkUnloaded(WEST_CHUNK, at(3));
        platforms.chunkUnloaded(EAST_CHUNK, at(20));
        assertEquals(Collections.singleton(EAST_CHUNK), platforms.chunksWithOneOn(track));
    }

    /** Somebody has broken it while the chunk was loaded again. */
    @Test
    void whatIsGoneDoesNotCount() {
        platforms.chunkUnloaded(WEST_CHUNK, at(3));
        platforms.chunkUnloaded(WEST_CHUNK, Collections.emptyMap());
        assertEquals(Collections.emptySet(), platforms.on(track));
        assertEquals(Collections.emptySet(), platforms.chunksWithOneOn(track));
    }
}
