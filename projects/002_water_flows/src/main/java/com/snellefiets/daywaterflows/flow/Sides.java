package com.snellefiets.daywaterflows.flow;

/** The four sides of a block or a chunk, always in this order: west, east, north, south. */
public final class Sides {

    public static final int COUNT = 4;
    public static final int[] DX = { -1, 1, 0, 0 };
    public static final int[] DZ = { 0, 0, -1, 1 };

    private Sides() {}

    static int opposite(int side) {
        return side ^ 1;
    }
}
