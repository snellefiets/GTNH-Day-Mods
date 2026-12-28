package com.snellefiets.daywaterflows.sealing;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

/** What has run out of leaks that are closed now, including the ponds below. It comes to rest by itself. */
final class Spill {

    /** This many blocks far one leak is followed. */
    private static final int LIMIT = 60_000;

    private final LongOpenHashSet blocks = new LongOpenHashSet();
    /** From here it still goes on. */
    private final LongArrayList path = new LongArrayList();
    private final LongOpenHashSet followed = new LongOpenHashSet();
    private int next;
    /** The lake above does not belong to it. */
    private int below;

    LongSet blocks() {
        return blocks;
    }

    void addAll(LongSet more) {
        blocks.addAll(more);
    }

    /** It has come to rest. From now on it counts like any lake. */
    void forget() {
        blocks.clear();
        followed.clear();
        path.clear();
        next = 0;
    }

    /** @return x and z of the chunks in which it lies, each as a position at height 0 */
    LongSet chunks() {
        LongOpenHashSet chunks = new LongOpenHashSet();
        for (long pos : blocks) {
            chunks
                .add(CoordinatePacker.pack(CoordinatePacker.unpackX(pos) >> 4, 0, CoordinatePacker.unpackZ(pos) >> 4));
        }
        return chunks;
    }

    /**
     * Everything that has already run out or is still flowing somewhere, and the ponds hanging on it. Through a jet it
     * does not go up again.
     *
     * @param border has just been chosen to close the leak
     */
    void begin(LongArrayList border, WayOut wayOut, int lowestOfLake) {
        path.clear();
        next = 0;
        below = lowestOfLake;
        LongOpenHashSet seen = new LongOpenHashSet(border);
        LongArrayList open = new LongArrayList(border);
        for (int i = 0; i < open.size(); i++) {
            long pos = open.getLong(i);
            if (Ways.height(pos) < below) {
                path.add(pos);
            }
            addOpenFrom(pos, wayOut, seen, open);
        }
        path.addAll(wayOut.reachedPonds());
    }

    private static void addOpenFrom(long pos, WayOut wayOut, LongOpenHashSet seen, LongArrayList open) {
        for (int way = Ways.FIRST_SIDE; way <= Ways.DOWN; way++) {
            long there = Ways.go(pos, way);
            if (wayOut.isOpen(there) && seen.add(there)) {
                open.add(there);
            }
        }
    }

    /** @return whether something is still missing */
    boolean follow(BlockCache view, Lakes lakes, int amount) {
        int end = Math.min(next + amount, LIMIT);
        while (next < path.size() && next < end) {
            long pos = path.getLong(next++);
            if (followed.add(pos)) {
                blocks.add(pos);
                followFrom(pos, view, lakes);
            }
        }
        return next < path.size() && next < LIMIT;
    }

    /** Sideways and downwards also through every trickle, from hollow to hollow. */
    private void followFrom(long pos, BlockCache view, Lakes lakes) {
        for (int way = Ways.UP; way <= Ways.DOWN; way++) {
            long there = Ways.go(pos, way);
            boolean goesOn = Ways.height(there) < below && !followed.contains(there)
                && (way == Ways.UP ? lakes.isLake(there) : view.level(there) > 0);
            if (goesOn) {
                path.add(there);
            }
        }
    }
}
