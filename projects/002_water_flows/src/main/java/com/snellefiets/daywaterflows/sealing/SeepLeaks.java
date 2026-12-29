package com.snellefiets.daywaterflows.sealing;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.SeepSearch;
import com.snellefiets.daywaterflows.flow.Sides;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

/**
 * Finds where a lake seeps away through blocks with gaps. Those stay where they are, they may be somebody's pipes. What
 * gets closed are the spots at which the water comes out behind them.
 */
final class SeepLeaks {

    /** Whoever needs more would have to wall in a whole pipe. */
    private static final int MAX = 8;

    private final BlockCache blocks;
    private final Lakes lakes;
    /** As far as something seeps. */
    private final SeepSearch near;
    /**
     * Twice as far. Every block of the lake beside a pipe sees another part of what lies open outside, and none of them
     * may wall in just its own part.
     */
    private final SeepSearch far;
    /** Behind leaks that were too wide in this pass. One pipe touches the lake in many places, but it counts once. */
    private final LongOpenHashSet tooWide = new LongOpenHashSet();

    SeepLeaks(BlockCache blocks, Lakes lakes, int distance) {
        this.blocks = blocks;
        this.lakes = lakes;
        near = new SeepSearch(distance);
        far = new SeepSearch(2 * distance);
    }

    /** A new pass. */
    void begin() {
        tooWide.clear();
    }

    /**
     * @param border gets the spots at which a block has to go
     * @return this many there are, 0 if there is nothing to do, otherwise {@link LeakRules#TOO_WIDE}
     */
    int search(IRuleWorld world, long start, LongArrayList border) {
        if (!isInLake(start) || lakes.isSpill(start) || exits(world, start, near).isEmpty()) {
            return 0;
        }
        LongOpenHashSet exits = exits(world, start, far);
        if (exits.size() <= MAX) {
            border.addAll(exits);
            return exits.size();
        }
        boolean isKnown = exits.longStream()
            .anyMatch(tooWide::contains);
        tooWide.addAll(exits);
        return isKnown ? 0 : LeakRules.TOO_WIDE;
    }

    /** A pit in its bed belongs to the lake as well, no matter how narrow it is. */
    private boolean isInLake(long start) {
        long pos = start;
        while (!lakes.isLake(pos)) {
            if (!lakes.isEnclosed(pos)) {
                return false;
            }
            pos = Ways.up(pos);
        }
        return true;
    }

    private LongOpenHashSet exits(IRuleWorld world, long start, SeepSearch search) {
        int x = CoordinatePacker.unpackX(start);
        int y = CoordinatePacker.unpackY(start);
        int z = CoordinatePacker.unpackZ(start);
        LongOpenHashSet exits = new LongOpenHashSet();
        for (int way = 0; way <= Sides.DOWN; way++) {
            if (SeepSearch.isEntry(world, x, y, z, way)) {
                search.follow(world, x + Sides.DX[way], y + Sides.DY[way], z + Sides.DZ[way], 0, (toX, toY, toZ) -> {
                    addIfOpen(CoordinatePacker.pack(toX, toY, toZ), exits);
                    return false;
                });
            }
        }
        return exits;
    }

    /** A fence across a canal gets no dam: on its other side is a lake again. */
    private void addIfOpen(long there, LongOpenHashSet exits) {
        int level = blocks.level(there);
        if (level != IRuleWorld.WALL && level < IRuleWorld.FULL && !lakes.isLake(there)) {
            exits.add(there);
        }
    }
}
