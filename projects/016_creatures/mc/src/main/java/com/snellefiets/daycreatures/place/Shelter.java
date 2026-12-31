package com.snellefiets.daycreatures.place;

import com.snellefiets.daycreatures.tree.BlockLook;

/** What is above and below the open sky. Trees do not count as a roof. */
public final class Shelter {

    private Shelter() {}

    /** Is there something else than a tree above this cell, for example a roof or the ceiling of a cave? */
    public static boolean covered(BlockLook look, int x, int y, int z) {
        for (int above = look.top(x, z); above > y; above--) if (!isTree(look, x, above, z)) return true;
        return false;
    }

    /** The cell for the feet on the ground below the trees, or NOWHERE if there is water, lava, mud or nothing. */
    public static int surface(BlockLook look, int x, int z) {
        int y = look.top(x, z);
        while (y > BlockLook.BOTTOM && isTree(look, x, y, z)) y--;
        if (y <= BlockLook.BOTTOM) return BlockLook.NOWHERE;
        return look.kind(x, y, z)
            .givesWay() ? BlockLook.NOWHERE : y + 1;
    }

    private static boolean isTree(BlockLook look, int x, int y, int z) {
        return look.kind(x, y, z)
            .partOfTree();
    }
}
