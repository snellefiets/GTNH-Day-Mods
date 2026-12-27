package com.snellefiets.daytoolstation.repair;

import java.util.Arrays;
import java.util.function.IntPredicate;

/** Counts how many ingots come from which slot. Knows nothing about Minecraft, so it can be tested on its own. */
final class Calculation {

    private Calculation() {}

    /** The tool on which the ingots are used one after the other. */
    interface Workpiece {

        /** This much is still missing, 0 = intact. */
        int missing();

        /** Another mod can limit how often a tool may be repaired. */
        boolean accepts(int slot);

        /** This much the next ingot from this slot would restore if it were fully used. */
        int gain(int slot);

        void consume(int slot);
    }

    /** What may happen to the ingot that restores more than is missing. */
    enum LastIngot {
        STAYS_IN_THE_SLOT,
        IS_USED_IN_PART
    }

    /**
     * The first slot is emptied first.
     *
     * @param available how many ingots are in each slot
     * @return how many are taken from each slot
     */
    static int[] count(Workpiece workpiece, int[] available, LastIngot lastIngot) {
        int[] amounts = new int[available.length];
        for (int slot = 0; slot < available.length; slot++) {
            while (amounts[slot] < available[slot] && isWorthIt(workpiece, slot, lastIngot)) {
                workpiece.consume(slot);
                amounts[slot]++;
            }
        }
        return amounts;
    }

    /** If not, the next slot may still hold something smaller that fits. */
    private static boolean isWorthIt(Workpiece workpiece, int slot, LastIngot lastIngot) {
        int missing = workpiece.missing();
        if (missing <= 0 || !workpiece.accepts(slot)) return false;
        int gain = workpiece.gain(slot);
        return gain > 0 && (gain <= missing || lastIngot == LastIngot.IS_USED_IN_PART);
    }

    /** The station skips empty slots when it takes the ingots, so they must not appear in the list. */
    static int[] perFilledSlot(int[] amounts, IntPredicate isFilled) {
        int[] filled = new int[amounts.length];
        int count = 0;
        for (int slot = 0; slot < amounts.length; slot++) {
            if (isFilled.test(slot)) filled[count++] = amounts[slot];
        }
        return Arrays.copyOf(filled, count);
    }
}
