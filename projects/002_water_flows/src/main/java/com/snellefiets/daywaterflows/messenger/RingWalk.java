package com.snellefiets.daywaterflows.messenger;

import com.snellefiets.daywaterflows.flow.Surface;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

/** A block at the surface, then its eight neighbors, then theirs, always through connected liquid. */
final class RingWalk {

    private static final long LOW_BITS = 0xFFFFFFFFL;

    private final Surface surface;
    private final int rings;
    private final LongArrayList spots = new LongArrayList();
    private final LongOpenHashSet known = new LongOpenHashSet();
    private int next;
    private int ring;
    /** In {@link #spots} the current ring ends before this one. */
    private int ringEnd = 1;
    private int x;
    private int z;

    RingWalk(Surface surface, int x, int z, int rings) {
        this.surface = surface;
        this.rings = rings;
        add(x, z);
    }

    /** @return {@code false} if there is no further one */
    boolean goOn() {
        if (next == spots.size()) {
            return false;
        }
        if (next == ringEnd) {
            ring++;
            ringEnd = spots.size();
        }
        long spot = spots.getLong(next);
        next++;
        x = (int) (spot >> 32);
        z = (int) spot;
        if (ring < rings) {
            addNeighbors();
        }
        return true;
    }

    private void addNeighbors() {
        for (int neighborX = x - 1; neighborX <= x + 1; neighborX++) {
            for (int neighborZ = z - 1; neighborZ <= z + 1; neighborZ++) {
                addIfWet(neighborX, neighborZ);
            }
        }
    }

    private void addIfWet(int spotX, int spotZ) {
        if (surface.isWet(spotX, spotZ)) {
            add(spotX, spotZ);
        }
    }

    private void add(int spotX, int spotZ) {
        long spot = (long) spotX << 32 | spotZ & LOW_BITS;
        if (known.add(spot)) {
            spots.add(spot);
        }
    }

    int x() {
        return x;
    }

    int z() {
        return z;
    }

    int level() {
        return surface.level(x, z);
    }
}
