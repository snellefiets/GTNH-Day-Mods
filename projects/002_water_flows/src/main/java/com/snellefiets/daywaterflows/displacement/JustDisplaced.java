package com.snellefiets.daywaterflows.displacement;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;

import com.snellefiets.daywaterflows.flow.ChunkData;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;

/**
 * What had to give way in this tick. It is noted in the chunk at once, so that nothing is missing even if the game
 * saves right now. But it only looks for room at the end of the tick, because until then someone may put it back.
 */
final class JustDisplaced {

    /** Only the last time for each place and liquid. */
    private Long2ObjectLinkedOpenHashMap<Displaced> added = new Long2ObjectLinkedOpenHashMap<>();
    /** Their tick is over, and they have not had their turn yet. */
    private final ArrayDeque<LeftoverSpot> searching = new ArrayDeque<>();

    /** Has nothing been displaced in this tick? */
    boolean isEmpty() {
        return added.isEmpty();
    }

    void add(Displaced entry) {
        Displaced previous = added.put(entry.place.key(), entry);
        if (previous != null) {
            searching.add(previous.place);
        }
        entry.place.change(entry.steps);
    }

    /**
     * There is liquid here again. If it is exactly as much as before within the same tick, someone only put it back,
     * and nothing has happened. Mostly that is Forge, because a protection mod forbids the placing.
     */
    void placed(LeftoverSpot place, int steps) {
        Displaced entry = added.get(place.key());
        if (entry != null && entry.before == steps) {
            added.remove(place.key());
            place.change(-entry.steps);
        }
    }

    /** They stay noted in the chunk. */
    void forget(ChunkData gone) {
        added.values()
            .removeIf(entry -> entry.place.data == gone);
        searching.removeIf(place -> place.data == gone);
    }

    /** @return everything from this tick. From now on it is their turn, see {@link #next} */
    Collection<Displaced> endTick() {
        if (added.isEmpty()) {
            return Collections.emptyList();
        }
        Collection<Displaced> all = added.values();
        added = new Long2ObjectLinkedOpenHashMap<>();
        for (Displaced entry : all) {
            searching.add(entry.place);
        }
        return all;
    }

    /** Is it still somebody's turn? */
    boolean isSearching() {
        return !searching.isEmpty();
    }

    LeftoverSpot next() {
        return searching.poll();
    }
}
