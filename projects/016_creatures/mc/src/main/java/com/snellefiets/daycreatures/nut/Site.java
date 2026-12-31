package com.snellefiets.daycreatures.nut;

import java.util.List;

import com.snellefiets.daycreatures.tree.BlockLook.Kind;
import com.snellefiets.daycreatures.tree.SiteLook;

/** Where a tree may grow by itself: only in the wild, and only in gaps. */
public final class Site {

    /** From the middle of every home, in blocks. */
    static final double FROM_HOMES = 64;
    /** To the next trunk. */
    private static final int FROM_TREES = 5;
    /** To anything somebody has built. */
    private static final int FROM_BUILDINGS = 8;
    // Above and below the feet
    private static final int DEEP = 3;
    private static final int HIGH = 5;

    private final SiteLook look;
    private final List<double[]> homes;

    /** @param homes the middle of each as x and z */
    public Site(SiteLook look, List<double[]> homes) {
        this.look = look;
        this.homes = homes;
    }

    /** Can it see everything around this place? What is not loaded could be somebody's garden. */
    public boolean isInSight(int x, int z) {
        for (int corner = 0; corner < 4; corner++) {
            int dx = corner % 2 == 0 ? -FROM_BUILDINGS : FROM_BUILDINGS;
            int dz = corner < 2 ? -FROM_BUILDINGS : FROM_BUILDINGS;
            if (!look.loaded(x + dx, z + dz)) return false;
        }
        return true;
    }

    /** @param y the cell above the ground */
    public boolean suits(int x, int y, int z) {
        for (double[] home : homes) if (Math.hypot(home[0] - x, home[1] - z) < FROM_HOMES) return false;
        boolean isOnSoil = look.kind(x, y - 1, z) == Kind.SOIL && look.kind(x, y, z) == Kind.FREE;
        return isOnSoil && look.top(x, z) < y && !hasTreeNearby(x, y, z) && !isSettled(x, y, z);
    }

    private boolean hasTreeNearby(int x, int y, int z) {
        for (int dx = -FROM_TREES; dx <= FROM_TREES; dx++) {
            for (int dz = -FROM_TREES; dz <= FROM_TREES; dz++) if (isTree(x + dx, y, z + dz)) return true;
        }
        return false;
    }

    /** In this column, a little above or below the feet as well. */
    private boolean isTree(int x, int y, int z) {
        for (int at = y - 1; at <= y + 2; at++) {
            if (look.kind(x, at, z) == Kind.WOOD || look.isSeedling(x, at, z)) return true;
        }
        return false;
    }

    /** Has anybody built something here? */
    private boolean isSettled(int x, int y, int z) {
        for (int dx = -FROM_BUILDINGS; dx <= FROM_BUILDINGS; dx++) {
            for (int dz = -FROM_BUILDINGS; dz <= FROM_BUILDINGS; dz++) if (isBuilt(x + dx, y, z + dz)) return true;
        }
        return false;
    }

    private boolean isBuilt(int x, int y, int z) {
        for (int at = y - DEEP; at <= y + HIGH; at++) if (look.isBuilt(x, at, z)) return true;
        return false;
    }
}
