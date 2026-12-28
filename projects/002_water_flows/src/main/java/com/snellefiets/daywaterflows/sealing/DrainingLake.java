package com.snellefiets.daywaterflows.sealing;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

/** The lake whose leak is being looked for, as far as it is known. */
final class DrainingLake {

    /** The part that borders on the leak. */
    private final LongOpenHashSet blocks = new LongOpenHashSet();
    private long highest;
    private int lowest;

    void clear() {
        blocks.clear();
    }

    void add(long pos) {
        blocks.add(pos);
    }

    /** More of it than was known so far, maybe further down. */
    void grow(long pos) {
        blocks.add(pos);
        lowest = Math.min(lowest, Ways.height(pos));
    }

    boolean contains(long pos) {
        return blocks.contains(pos);
    }

    boolean isEmpty() {
        return blocks.isEmpty();
    }

    LongOpenHashSet blocks() {
        return blocks;
    }

    long highest() {
        return highest;
    }

    /** This far down it reaches. */
    int lowest() {
        return lowest;
    }

    /**
     * If the water falls into a pond, that one is also upstream of some of what moves here. But nothing runs out of it
     * that did not come from above. So only the topmost lake counts, as deep as it is connected.
     */
    void keepTopmost() {
        if (blocks.isEmpty()) {
            return;
        }
        int height = Integer.MIN_VALUE;
        for (long pos : blocks) {
            if (Ways.height(pos) > height) {
                height = Ways.height(pos);
                highest = pos;
            }
        }
        lowest = lowestConnected();
        blocks.removeIf((long pos) -> Ways.height(pos) < lowest);
    }

    /** Goes down from the highest block, also over edges and corners. */
    private int lowestConnected() {
        LongOpenHashSet seen = new LongOpenHashSet();
        LongArrayList path = new LongArrayList();
        seen.add(highest);
        path.add(highest);
        int deepest = Ways.height(highest);
        for (int i = 0; i < path.size(); i++) {
            long pos = path.getLong(i);
            deepest = Math.min(deepest, Ways.height(pos));
            addTouching(pos, seen, path);
        }
        return deepest;
    }

    private void addTouching(long pos, LongOpenHashSet seen, LongArrayList path) {
        for (int n = 0; n < 27; n++) {
            long there = Ways.move(pos, n % 3 - 1, n / 9 - 1, n / 3 % 3 - 1);
            if (blocks.contains(there) && seen.add(there)) {
                path.add(there);
            }
        }
    }
}
