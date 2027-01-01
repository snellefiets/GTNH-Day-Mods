package com.snellefiets.daywaterflows.messenger;

import com.snellefiets.daywaterflows.flow.Surface;

/**
 * The full water around the target gives to the low water around the start, block for block and ring after ring, 1 step
 * each.
 */
final class RingSharing {

    /** After this many pairs in a row without a difference there is nothing more to share. */
    private static final int PAIRS_IN_VAIN = 64;

    private final Surface surface;
    private final GivingRule rule;
    private final RingWalk low;
    private final RingWalk full;
    /** What the two blocks in the middle had at the beginning. */
    private final int lowLevel;
    private final int fullLevel;
    private boolean movesLow;
    private boolean movesFull;
    private int inVain;
    private int moved;

    /** Both walks have not begun yet. */
    RingSharing(Surface surface, GivingRule rule, RingWalk low, RingWalk full) {
        this.surface = surface;
        this.rule = rule;
        this.low = low;
        this.full = full;
        low.goOn();
        full.goOn();
        lowLevel = low.level();
        fullLevel = full.level();
    }

    /**
     * One pair of blocks.
     *
     * @return {@code false} if it is done
     */
    boolean goOn() {
        if (movesLow && !low.goOn() || movesFull && !full.goOn()) {
            return false;
        }
        int here = low.level();
        int there = full.level();
        if (rule.isEnough(here, there) && rule.give(surface, full, low)) {
            moved++;
            inVain = 0;
            movesLow = true;
            movesFull = true;
        } else {
            inVain++;
            skipWhoDoesNotFit(here, there);
        }
        return inVain < PAIRS_IN_VAIN;
    }

    /** One of the two may still find a better partner in the next block of the other one. */
    private void skipWhoDoesNotFit(int here, int there) {
        boolean isStillLow = rule.isEnough(here, fullLevel);
        boolean isStillFull = rule.isEnough(lowLevel, there);
        movesLow = !isStillLow || isStillFull;
        movesFull = !isStillFull || isStillLow;
    }

    /** So many steps it was so far. */
    int moved() {
        return moved;
    }
}
