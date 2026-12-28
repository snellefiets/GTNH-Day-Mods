package com.snellefiets.daywaterflows.sealing;

import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.LoadedChunks;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;

/**
 * Chunks that are to be sealed and around which everything is loaded. The turn always goes to the one that is closest
 * to a player.
 */
final class SealingQueue {

    private final LoadedChunks chunks;
    /** This many chunks all around have to be there. */
    private final int rings;
    private final ToDoubleFunction<ChunkData> distance;
    /** Does something have to be done on this chunk? */
    private final Predicate<ChunkData> isMeant;
    /** Can it start at once, or is something still missing around it? Only asks when one is about to get a turn. */
    private final Predicate<ChunkData> canStart;
    private final ReferenceOpenHashSet<ChunkData> ready = new ReferenceOpenHashSet<>();

    /** @param distance the smallest one has its turn first */
    SealingQueue(LoadedChunks chunks, int rings, ToDoubleFunction<ChunkData> distance, Predicate<ChunkData> isMeant,
        Predicate<ChunkData> canStart) {
        this.chunks = chunks;
        this.rings = rings;
        this.distance = distance;
        this.isMeant = isMeant;
        this.canStart = canStart;
    }

    /** A new chunk can be the last one that its neighbors or itself were still missing. */
    void loaded(ChunkData added) {
        chunks.forEachAround(added.chunk.xPosition, added.chunk.zPosition, rings, this::enqueue);
    }

    void enqueue(ChunkData data) {
        if (isMeant.test(data) && chunks.allAround(data, rings, neighbor -> true)) {
            ready.add(data);
        }
    }

    /** Now others are meant than before. The marks are enough for that, no block is read. */
    void switchOver() {
        ready.clear();
        for (ChunkData data : chunks.all()) {
            enqueue(data);
        }
    }

    void unloaded(ChunkData gone) {
        ready.remove(gone);
        chunks.forEachAround(gone.chunk.xPosition, gone.chunk.zPosition, rings, ready::remove);
    }

    /** Takes out the nearest one that is still meant. {@code null} if none can get a turn right now. */
    ChunkData take() {
        ready.removeIf(data -> !isMeant.test(data));
        ChunkData nearest = null;
        double smallest = Double.MAX_VALUE;
        for (ChunkData data : ready) {
            double toPlayer = distance.applyAsDouble(data);
            if (toPlayer < smallest && canStart.test(data)) {
                smallest = toPlayer;
                nearest = data;
            }
        }
        if (nearest != null) {
            ready.remove(nearest);
        }
        return nearest;
    }

    int count() {
        return ready.size();
    }
}
