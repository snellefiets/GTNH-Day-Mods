package com.snellefiets.daywaterflows.sealing;

import it.unimi.dsi.fastutil.longs.LongComparator;
import it.unimi.dsi.fastutil.longs.LongHeapPriorityQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

/** Tells the ponds into which a lake drains from the lake itself. What it has found out only holds for one search. */
final class Ponds {

    enum Kind {
        /** Connected without a detour through the leak. */
        SAME_LAKE,
        POND,
        /** Too small to catch anything, the water only runs through there. */
        LEDGE
    }

    /** This many blocks far it searches whether two pieces of lake are connected. */
    private static final int RANGE = 2000;
    private static final int SMALLEST_POND = 64;

    private final Lakes lakes;
    private final DrainingLake lake;
    private final LongOpenHashSet ponds = new LongOpenHashSet();
    private final LongOpenHashSet ledges = new LongOpenHashSet();

    Ponds(Lakes lakes, DrainingLake lake) {
        this.lakes = lakes;
        this.lake = lake;
    }

    void begin() {
        ponds.clear();
        ledges.clear();
    }

    /** Is that known already? */
    boolean isPond(long pos) {
        return ponds.contains(pos);
    }

    /** Is that known already? */
    boolean isLedge(long pos) {
        return ledges.contains(pos);
    }

    /** Where does this piece of lake belong? Searches towards the draining one first. */
    Kind examine(long start) {
        LongOpenHashSet seen = new LongOpenHashSet();
        LongHeapPriorityQueue path = new LongHeapPriorityQueue(
            (LongComparator) (a, b) -> Integer.compare(distance(a), distance(b)));
        seen.add(start);
        path.enqueue(start);
        boolean isKnownPond = false;
        for (int i = 0; i < RANGE && !path.isEmpty() && !isKnownPond; i++) {
            long pos = path.dequeueLong();
            for (int way = Ways.UP; way <= Ways.DOWN; way++) {
                long there = Ways.go(pos, way);
                if (lake.contains(there)) {
                    return Kind.SAME_LAKE;
                }
                // Otherwise a big one would be searched anew from every spot of its shore
                isKnownPond |= ponds.contains(there);
                if (lakes.isLake(there) && seen.add(there)) {
                    path.enqueue(there);
                }
            }
        }
        return remember(seen, isKnownPond || seen.size() >= SMALLEST_POND ? Kind.POND : Kind.LEDGE);
    }

    private int distance(long pos) {
        return Ways.distance(pos, lake.highest());
    }

    private Kind remember(LongOpenHashSet piece, Kind kind) {
        (kind == Kind.POND ? ponds : ledges).addAll(piece);
        return kind;
    }
}
