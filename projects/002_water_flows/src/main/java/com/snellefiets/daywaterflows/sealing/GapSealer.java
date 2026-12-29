package com.snellefiets.daywaterflows.sealing;

import com.snellefiets.daywaterflows.flow.SeepSearch;
import com.snellefiets.daywaterflows.flow.Sides;

/** Closes on first contact what lies open behind blocks with gaps, such as the fences of a ruin beside a lake. */
final class GapSealer {

    private final SeepSearch search;

    GapSealer(int distance) {
        search = new SeepSearch(distance);
    }

    /**
     * Also closes something in a neighbor chunk that is ready already. When that one had its turn, this source counted
     * as a wall for it.
     *
     * @param x   the source, like y and z
     * @param way to the block that may have gaps
     */
    void close(ISealingWorld world, int x, int y, int z, int way) {
        if (SeepSearch.isEntry(world, x, y, z, way)) {
            search.follow(world, x + Sides.DX[way], y + Sides.DY[way], z + Sides.DZ[way], 0, (toX, toY, toZ) -> {
                if (isOpen(world, toX, toY, toZ)) {
                    world.seal(toX, toY, toZ);
                }
                return false;
            });
        }
    }

    /** Old flowing still disappears, then there would be a hole. */
    private static boolean isOpen(ISealingWorld world, int x, int y, int z) {
        int here = world.read(x, y, z);
        return here < 0 ? !world.isReady(-here, x, z) : here == ISealingWorld.NONE && world.isFree(x, y, z);
    }
}
