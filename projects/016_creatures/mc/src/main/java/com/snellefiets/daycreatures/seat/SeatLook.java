package com.snellefiets.daycreatures.seat;

import com.snellefiets.daycreatures.tree.BlockLook;

/** All a bird needs to know about the blocks it could land on. Behind an interface, so they can be drawn in a test. */
public interface SeatLook extends BlockLook {

    /** x, y and z of the point to stand on, as one sees the block, {@code null} if there is none. */
    double[] surface(int x, int y, int z);

    /** Does it hurt to touch this block? */
    boolean hurts(int x, int y, int z);

    /** Has probably a human put it there? */
    boolean isBuilt(int x, int y, int z);

    /** Nothing one could see, or only a little snow. */
    boolean isClear(int x, int y, int z);
}
