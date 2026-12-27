package com.snellefiets.daylift.track;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

import net.minecraft.world.ChunkCoordIntPair;

/**
 * The last state of every spot that was important once, per chunk. While a chunk is not loaded, this is what counts.
 * Works without a world.
 */
final class Sightings {

    private static final int WORLD_HEIGHT = 256;

    /** Looks into the world. */
    interface Source {

        boolean isLoaded(ChunkCoordIntPair chunk);

        /** Only for a spot that is loaded. */
        Sighting look(BlockPos pos);
    }

    private final Source source;
    private final Map<ChunkCoordIntPair, Map<BlockPos, Sighting>> perChunk = new HashMap<>();

    Sightings(Source source) {
        this.source = source;
    }

    Sighting at(BlockPos pos) {
        return at(pos, chunk -> false);
    }

    /** @param load loads the chunk of a spot that was never seen before, and says whether that worked */
    Sighting at(BlockPos pos, Predicate<ChunkCoordIntPair> load) {
        if (pos.y < 0 || pos.y >= WORLD_HEIGHT) return Sighting.NOTHING;
        ChunkCoordIntPair chunk = Chunks.of(pos);
        Map<BlockPos, Sighting> inChunk = perChunk.computeIfAbsent(chunk, key -> new HashMap<>());
        Sighting before = inChunk.get(pos);
        boolean canLook = source.isLoaded(chunk) || before == null && load.test(chunk);
        if (!canLook) return before == null ? Sighting.NOTHING : before;
        Sighting now = source.look(pos);
        inChunk.put(pos, now);
        return now;
    }

    /**
     * Something may have been built there since the last time. The chunk is gone in a moment, now everything is still
     * there.
     */
    void lookAgain(ChunkCoordIntPair chunk) {
        Map<BlockPos, Sighting> inChunk = perChunk.get(chunk);
        if (inChunk == null || !source.isLoaded(chunk)) return;
        inChunk.replaceAll((pos, sighting) -> source.look(pos));
    }
}
