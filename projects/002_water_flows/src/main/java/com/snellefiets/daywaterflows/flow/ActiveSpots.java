package com.snellefiets.daywaterflows.flow;

import java.util.Arrays;

/**
 * The active blocks of one liquid in a chunk. A block stays marked until it really is calculated. So if a round breaks
 * off, it is not forgotten.
 */
final class ActiveSpots {

    /** One bit per block in the chunk. */
    private final long[] marked = new long[ChunkData.SPOTS / Long.SIZE];
    private int count;
    /** Who belongs in the next round, in the order of waking. */
    private char[] queued = new char[32];
    private int queuedCount;

    /** @return {@code false} if the block was already marked */
    boolean add(int spot) {
        if (isMarked(spot)) {
            return false;
        }
        marked[spot >> 6] |= 1L << spot;
        count++;
        queue(spot);
        return true;
    }

    /** The block is calculated now. {@code false} if it is not active at all anymore. */
    boolean take(int spot) {
        if (!isMarked(spot)) {
            return false;
        }
        marked[spot >> 6] &= ~(1L << spot);
        count--;
        return true;
    }

    /** All that are waiting for the next round. Afterwards only those wait that are woken from now on. */
    char[] nextRound() {
        char[] round = Arrays.copyOf(queued, queuedCount);
        queuedCount = 0;
        return round;
    }

    int count() {
        return count;
    }

    int[] list() {
        int[] list = new int[count];
        int n = 0;
        for (int word = 0; word < marked.length; word++) {
            for (long bits = marked[word]; bits != 0; bits &= bits - 1) {
                list[n++] = word << 6 | Long.numberOfTrailingZeros(bits);
            }
        }
        return list;
    }

    /** All marked ones wait for the next round again. For a chunk that has just been loaded. */
    void queueAll() {
        queuedCount = 0;
        for (int spot : list()) {
            queue(spot);
        }
    }

    private boolean isMarked(int spot) {
        return (marked[spot >> 6] & 1L << spot) != 0;
    }

    /** Goes into the next round. The block has to be marked already. */
    void queue(int spot) {
        if (queuedCount == queued.length) {
            queued = Arrays.copyOf(queued, queuedCount * 2);
        }
        queued[queuedCount++] = (char) spot;
    }
}
