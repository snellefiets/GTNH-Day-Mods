package com.snellefiets.daywaterflows.sealing;

import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.Sides;

import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;

/**
 * Around a hole the lake sinks like a funnel. This tells what still belongs to it from what the lake has already lost.
 * What it has found out only holds for one search.
 */
final class Funnel {

    /** This far around a hole the lake may have sunk. */
    private static final int RANGE = 32;
    /** Just below what is known of the lake so far, it often still goes on. */
    private static final int BELOW_KNOWN = 2;
    /** In the funnel there is lake in this many of the four directions. In front of a hole in the shore it is one. */
    private static final int LAKE_DIRECTIONS = 2;

    private final BlockCache blocks;
    private final Lakes lakes;
    private final DrainingLake lake;
    private final Long2BooleanOpenHashMap known = new Long2BooleanOpenHashMap();

    Funnel(BlockCache blocks, Lakes lakes, DrainingLake lake) {
        this.blocks = blocks;
        this.lakes = lakes;
        this.lake = lake;
    }

    void begin() {
        known.clear();
    }

    /** Nothing stands here that could still belong to the funnel. */
    boolean isThin(long pos) {
        return blocks.level(pos) < Lakes.FUNNEL && blocks.level(Ways.down(pos)) < Lakes.NEARLY_FULL
            && (Ways.height(pos) < lake.lowest() || !isFunnel(pos));
    }

    /**
     * Around a big hole the lake sinks so far that almost nothing stands here anymore. Then there is still lake below,
     * or it stands all around. What is lost through the hole only counts further down.
     */
    private boolean isFunnel(long pos) {
        if (!known.containsKey(pos)) {
            known.put(pos, isAboveLake(pos) || isInLake(pos));
        }
        return known.get(pos);
    }

    private boolean isAboveLake(long pos) {
        long deeper = Ways.move(pos, 0, -2, 0);
        while (Ways.height(deeper) >= lake.lowest() - BELOW_KNOWN) {
            int level = blocks.level(deeper);
            if (level == IRuleWorld.WALL || level >= Lakes.NEARLY_FULL) {
                return level != IRuleWorld.WALL;
            }
            deeper = Ways.down(deeper);
        }
        return false;
    }

    private boolean isInLake(long pos) {
        int count = 0;
        for (int side = 0; side < Sides.COUNT; side++) {
            count += isLakeTowards(pos, side) ? 1 : 0;
        }
        return count >= LAKE_DIRECTIONS;
    }

    private boolean isLakeTowards(long pos, int side) {
        for (int distance = 1; distance <= RANGE; distance++) {
            long there = Ways.beside(pos, side, distance);
            int level = blocks.level(there);
            if (level == IRuleWorld.WALL) {
                return false;
            }
            // Its surface is often only a thin film above full water
            if (level >= Lakes.NEARLY_FULL || blocks.level(Ways.down(there)) >= Lakes.NEARLY_FULL) {
                return true;
            }
        }
        return false;
    }

    /** Is there water there, or is some about to run in from the side? In a whirl there is also air now and then. */
    boolean refills(long pos) {
        int level = blocks.level(pos);
        if (level != 0) {
            return level > 0;
        }
        for (int side = 0; side < Sides.COUNT; side++) {
            if (lakes.isFull(Ways.go(pos, side))) {
                return true;
            }
        }
        return false;
    }

    /** This many steps the lake loses if it fills up here. In the funnel and on its surface none. */
    int loss(long pos) {
        // A full jet below the hole does not belong to the lake anymore either
        return Ways.height(pos) >= lake.lowest() && !isThin(pos) ? 0 : Math.max(1, IRuleWorld.FULL - blocks.level(pos));
    }
}
