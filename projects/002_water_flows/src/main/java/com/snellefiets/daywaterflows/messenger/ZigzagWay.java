package com.snellefiets.daywaterflows.messenger;

import com.snellefiets.daywaterflows.flow.Sides;
import com.snellefiets.daywaterflows.flow.Surface;

/**
 * Straight ahead, and at every shore on in a random direction. It only turns back in a dead end. Now and then it also
 * turns in open water, otherwise it would never get off the edge of a square basin.
 */
final class ZigzagWay implements IWay {

    private static final int NONE = -1;
    /** On average it turns after this many blocks, even without a shore. */
    private static final int BLOCKS_STRAIGHT = 32;

    private final Surface surface;
    private int x;
    private int z;
    private int direction;
    /** {@link #NONE} as long as it has not moved. */
    private int cameFrom = NONE;
    private int gone;

    ZigzagWay(Surface surface, int x, int z) {
        this.surface = surface;
        this.x = x;
        this.z = z;
        direction = surface.world.random(Sides.COUNT);
    }

    @Override
    public boolean goOn() {
        if (!surface.isWetBeside(x, z, direction) || surface.world.random(BLOCKS_STRAIGHT) == 0) {
            direction = otherDirection();
            if (direction == NONE) {
                return false;
            }
        }
        x += Sides.DX[direction];
        z += Sides.DZ[direction];
        cameFrom = Sides.opposite(direction);
        gone++;
        return true;
    }

    private int otherDirection() {
        int choice = NONE;
        int ties = 0;
        for (int side = 0; side < Sides.COUNT; side++) {
            if (side != cameFrom && surface.isWetBeside(x, z, side)) {
                ties++;
                choice = surface.world.random(ties) == 0 ? side : choice;
            }
        }
        if (choice == NONE && cameFrom != NONE && surface.isWetBeside(x, z, cameFrom)) {
            return cameFrom;
        }
        return choice;
    }

    @Override
    public int x() {
        return x;
    }

    @Override
    public int z() {
        return z;
    }

    @Override
    public int gone() {
        return gone;
    }
}
