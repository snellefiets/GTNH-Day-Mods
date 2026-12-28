package com.snellefiets.daywaterflows.sealing;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

/** Goes from a spot at which something moves to the lake from which it comes. */
final class Upstream {

    /** This many wet spots far it goes. */
    private static final int LIMIT = 1000;

    private final BlockCache blocks;
    private final Lakes lakes;
    /** Everything wet between the spot and the lake. */
    private final LongArrayList path = new LongArrayList();

    Upstream(BlockCache blocks, Lakes lakes) {
        this.blocks = blocks;
        this.lakes = lakes;
    }

    LongArrayList path() {
        return path;
    }

    /**
     * Until it is lake everywhere or nothing comes anymore.
     *
     * @param lake    is empty afterwards if there is none
     * @param done    from here nothing comes out of a leak anymore
     * @param tooWide belongs to a leak that cannot be closed. Whatever ends up there is not looked at again
     */
    void find(long start, DrainingLake lake, LongSet done, LongSet tooWide) {
        lake.clear();
        path.clear();
        LongOpenHashSet seen = new LongOpenHashSet();
        if (isLeaky(start)) {
            lake.add(start);
            beginAround(start, seen);
        } else {
            seen.add(start);
            path.add(start);
        }
        for (int i = 0; i < path.size() && i < LIMIT; i++) {
            long pos = path.getLong(i);
            if (tooWide.contains(pos)) {
                lake.clear();
                return;
            }
            for (int way = Ways.FIRST_SIDE; way <= Ways.DOWN; way++) {
                goOn(Ways.comeFrom(pos, way), lake, done, seen);
            }
        }
        path.size(Math.min(path.size(), LIMIT));
        lake.keepTopmost();
    }

    /** The spot is draining itself right now. Everything beside and below then belongs to the leak. */
    private void beginAround(long start, LongOpenHashSet seen) {
        for (int way = Ways.FIRST_SIDE; way <= Ways.DOWN; way++) {
            long there = Ways.go(start, way);
            if (!blocks.isWall(there) && !lakes.isLake(there) && seen.add(there)) {
                path.add(there);
            }
        }
    }

    private void goOn(long there, DrainingLake lake, LongSet done, LongOpenHashSet seen) {
        if (blocks.level(there) <= 0) {
            return;
        }
        if (isLeaky(there)) {
            lake.add(there);
        } else if (!done.contains(there) && seen.add(there)) {
            path.add(there);
        }
    }

    /** The search goes through the ponds below a leak that has just closed as through flowing water. */
    private boolean isLeaky(long pos) {
        return lakes.isLake(pos) && !lakes.isSpill(pos);
    }
}
