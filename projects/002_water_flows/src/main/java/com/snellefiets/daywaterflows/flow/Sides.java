package com.snellefiets.daywaterflows.flow;

/**
 * The four sides of a block or a chunk, always in this order: west, east, north, south. A block also has a side below
 * and
 * one above, they come after that and do not count.
 */
public final class Sides {

    public static final int COUNT = 4;
    public static final int DOWN = 4;
    public static final int UP = 5;
    public static final int[] DX = { -1, 1, 0, 0, 0, 0 };
    public static final int[] DY = { 0, 0, 0, 0, -1, 1 };
    public static final int[] DZ = { 0, 0, -1, 1, 0, 0 };

    private Sides() {}

    public static int opposite(int side) {
        return side ^ 1;
    }

    /**
     * West and east lie across north and south.
     *
     * @param which 0 or 1, which of the two
     */
    public static int across(int side, int which) {
        return (side < 2 ? 2 : 0) + which;
    }
}
