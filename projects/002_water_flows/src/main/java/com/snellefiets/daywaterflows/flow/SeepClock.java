package com.snellefiets.daywaterflows.flow;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;

/** Remembers which blocks with gaps have just let something through. Nobody has to save that. */
final class SeepClock {

    /** This often it forgets the ones that are long over. */
    private static final int CLEANUP_TICKS = 1200;

    /** From this tick on the block lets something through again. */
    private final Long2LongOpenHashMap next = new Long2LongOpenHashMap();
    private long now;

    void tick() {
        now++;
        if (now % CLEANUP_TICKS == 0) {
            next.values()
                .removeIf((long tick) -> tick <= now);
        }
    }

    boolean isResting(long block) {
        return next.get(block) > now;
    }

    /** Whoever comes a little late does not lose that time. Liquid only gets its turn every few ticks. */
    void rest(long block, int ticks) {
        long due = next.get(block);
        boolean isOnTime = due > 0 && now - due < ticks;
        next.put(block, (isOnTime ? due : now) + ticks);
    }

    int size() {
        return next.size();
    }
}
