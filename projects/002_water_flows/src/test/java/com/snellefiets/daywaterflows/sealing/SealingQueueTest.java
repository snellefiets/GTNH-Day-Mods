package com.snellefiets.daywaterflows.sealing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.world.chunk.Chunk;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.LoadedChunks;

/** A square of empty chunks. The player stands in chunk 0, 0. */
class SealingQueueTest {

    private static final int RADIUS = 4;
    private static final int RINGS = 1;

    private final LoadedChunks chunks = new LoadedChunks();
    private final Set<ChunkData> meant = new HashSet<>();
    private final Set<ChunkData> blocked = new HashSet<>();
    private final SealingQueue queue = new SealingQueue(
        chunks,
        RINGS,
        data -> Math.hypot(data.chunk.xPosition, data.chunk.zPosition),
        meant::contains,
        data -> chunks.areGenerated(data, RINGS) && !blocked.contains(data));

    @BeforeEach
    void loadSquare() {
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                chunks.add(chunk(x, z));
            }
        }
    }

    private static ChunkData chunk(int x, int z) {
        ChunkData data = new ChunkData();
        data.chunk = new Chunk(null, x, z);
        data.chunk.isTerrainPopulated = true;
        return data;
    }

    private ChunkData order(int x, int z) {
        ChunkData data = chunks.at(x, z);
        meant.add(data);
        queue.enqueue(data);
        return data;
    }

    @Test
    void theNearestOneComesFirst() {
        ChunkData far = order(3, 0);
        ChunkData near = order(0, 1);
        ChunkData middle = order(-2, 0);
        assertEquals(3, queue.count());
        assertSame(near, queue.take());
        assertSame(middle, queue.take());
        assertSame(far, queue.take());
        assertNull(queue.take());
    }

    @Test
    void nobodyGetsATurnWithoutAnOrder() {
        queue.switchOver();
        assertNull(queue.take());
    }

    /** At the edge of the loaded world the last ring is missing. */
    @Test
    void waitsUntilEverythingAroundIsLoaded() {
        ChunkData atEdge = order(RADIUS, 0);
        assertNull(queue.take());
        for (int z = -1; z <= 1; z++) {
            ChunkData added = chunk(RADIUS + 1, z);
            chunks.add(added);
            queue.loaded(added);
        }
        assertSame(atEdge, queue.take());
    }

    @Test
    void waitsUntilEverythingAroundIsGenerated() {
        ChunkData ordered = order(1, 1);
        Chunk neighbor = chunks.at(2, 2).chunk;
        neighbor.isTerrainPopulated = false;
        assertFalse(chunks.areGenerated(ordered, RINGS));
        assertNull(queue.take());
        neighbor.isTerrainPopulated = true;
        assertTrue(chunks.areGenerated(ordered, RINGS));
        assertSame(ordered, queue.take());
    }

    @Test
    void anUnloadedNeighborEndsTheWaiting() {
        ChunkData ordered = order(1, 1);
        ChunkData gone = chunks.remove(chunks.at(2, 1).chunk);
        queue.unloaded(gone);
        assertNull(queue.take());
        chunks.add(gone);
        queue.loaded(gone);
        assertSame(ordered, queue.take());
    }

    /**
     * It was skipped because of its neighbor, and with that the command is over. Later nobody may place blocks here.
     */
    @Test
    void whatNobodyWantsAnymoreGetsNoTurnLater() {
        ChunkData skipped = order(1, 1);
        blocked.add(skipped);
        assertNull(queue.take());
        meant.remove(skipped);
        blocked.remove(skipped);
        assertNull(queue.take());
    }

    /** While a chunk has its turn, a neighbor is loaded. */
    @Test
    void nobodyGetsTwoTurnsForOneOrder() {
        ChunkData ordered = order(1, 1);
        assertSame(ordered, queue.take());
        queue.loaded(chunks.at(2, 1));
        meant.remove(ordered);
        assertNull(queue.take());
    }
}
