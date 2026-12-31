package com.snellefiets.daycreatures.place;

/** The only place that decides what counts as a wood. */
public final class Population {

    /** An area reaches this far around its middle, in blocks. */
    public static final int AREA = 32;

    private static final int FEWEST_TREES = 5;

    private Population() {}

    /** Do this many trees in one area make a wood? */
    public static boolean isWood(int trees) {
        return trees >= FEWEST_TREES;
    }
}
