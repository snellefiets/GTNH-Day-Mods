package com.snellefiets.daylift.track;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

import net.minecraft.world.ChunkCoordIntPair;

/**
 * Remembers the platforms whose chunk is not loaded. As soon as the chunk is back, what counts is in the world. Works
 * without one.
 */
final class DistantPlatforms {

    /** Where one was when its chunk was unloaded. */
    private static final class Distant {

        final StopPoint lastStop;
        final ChunkCoordIntPair chunk;

        Distant(StopPoint lastStop, ChunkCoordIntPair chunk) {
            this.lastStop = lastStop;
            this.chunk = chunk;
        }
    }

    private final Predicate<ChunkCoordIntPair> isLoaded;
    private final Map<UUID, Distant> platforms = new HashMap<>();

    DistantPlatforms(Predicate<ChunkCoordIntPair> isLoaded) {
        this.isLoaded = isLoaded;
    }

    /** @param present every platform in this chunk and where it hangs */
    void chunkUnloaded(ChunkCoordIntPair chunk, Map<UUID, StopPoint> present) {
        // Whatever was here last time and is missing now has been broken or has moved on
        platforms.values()
            .removeIf(platform -> platform.chunk.equals(chunk));
        present.forEach((id, lastStop) -> platforms.put(id, new Distant(lastStop, chunk)));
    }

    Set<UUID> on(Track track) {
        Set<UUID> found = new HashSet<>();
        platforms.forEach((id, platform) -> { if (isOn(track, platform)) found.add(id); });
        return found;
    }

    Set<ChunkCoordIntPair> chunksWithOneOn(Track track) {
        Set<ChunkCoordIntPair> found = new HashSet<>();
        for (Distant platform : platforms.values()) if (isOn(track, platform)) found.add(platform.chunk);
        return found;
    }

    private boolean isOn(Track track, Distant platform) {
        return !isLoaded.test(platform.chunk) && track.has(platform.lastStop);
    }
}
