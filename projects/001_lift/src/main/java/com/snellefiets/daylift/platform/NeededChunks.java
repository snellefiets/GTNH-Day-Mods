package com.snellefiets.daylift.platform;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.world.ChunkCoordIntPair;

/** Which chunks a platform needs during a ride, and for how long after it. Works without a world. */
final class NeededChunks {

    /** 5 seconds, otherwise moving back and forth would load and unload all the time. */
    static final int TICKS_AFTER_STOPPING = 100;

    /** What it needs during the whole ride, no matter where it is right now. */
    private Set<ChunkCoordIntPair> always = Collections.emptySet();
    /** The one it is in. */
    private ChunkCoordIntPair here;
    private int remaining;

    void setAlways(Collection<ChunkCoordIntPair> chunks) {
        always = new HashSet<>(chunks);
    }

    Set<ChunkCoordIntPair> always() {
        return always;
    }

    /** It is in this chunk now. */
    void moveTo(ChunkCoordIntPair chunk) {
        here = chunk;
    }

    boolean isIn(ChunkCoordIntPair chunk) {
        return chunk.equals(here);
    }

    /** What it always needs, and the surroundings of the platform. */
    Set<ChunkCoordIntPair> all() {
        Set<ChunkCoordIntPair> all = new HashSet<>(always);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) all.add(new ChunkCoordIntPair(here.chunkXPos + x, here.chunkZPos + z));
        }
        return all;
    }

    /** It is moving, or it will in a moment. */
    void keep() {
        remaining = TICKS_AFTER_STOPPING;
    }

    /** One tick without moving. */
    void countDown() {
        remaining--;
    }

    boolean isTimeOver() {
        return remaining <= 0;
    }
}
