package com.snellefiets.daycreatures.tree;

import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** Is there something to hold on to in a tree? It may just have been felled. */
public final class Foothold {

    private static final int[][] SIDES = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

    private Foothold() {}

    /** Leaves around it, anything below it, or wood right beside it or its feet. */
    public static boolean isAt(BlockLook look, int x, int y, int z) {
        if (look.kind(x, y, z) == Kind.LEAVES || look.kind(x, y - 1, z) != Kind.FREE) return true;
        for (int[] side : SIDES) {
            if (look.kind(x + side[0], y, z + side[1]) == Kind.WOOD) return true;
            if (look.kind(x + side[0], y - 1, z + side[1]) == Kind.WOOD) return true;
        }
        return false;
    }
}
