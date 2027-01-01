package com.snellefiets.daywaterflows.messenger;

import com.snellefiets.daywaterflows.flow.Sides;
import com.snellefiets.daywaterflows.flow.Surface;

/**
 * Straight to the shore, then along it with one hand on it. Every now and then it looks out into the water, that does
 * not count for the distance.
 */
final class ShoreWay implements IWay {

    private static final int BLOCKS_BETWEEN_LOOKS = 8;
    private static final int LOOK_BLOCKS = 10;
    /** The next side in this direction of rotation: west, east, north, south. */
    private static final int[] CLOCKWISE = { 2, 3, 1, 0 };
    private static final int[] COUNTERCLOCKWISE = { 3, 2, 0, 1 };

    private final Surface surface;
    /** The turn towards the shore, and the one away from it. */
    private final int[] towards;
    private final int[] away;
    private int x;
    private int z;
    private int direction;
    private boolean isAtShore;
    private int gone;
    private int lookX;
    private int lookZ;
    /** So many blocks are left of the look out into the water. */
    private int lookLeft;

    ShoreWay(Surface surface, int x, int z) {
        this.surface = surface;
        this.x = lookX = x;
        this.z = lookZ = z;
        direction = surface.world.random(Sides.COUNT);
        boolean isClockwise = surface.world.random(2) == 0;
        towards = isClockwise ? CLOCKWISE : COUNTERCLOCKWISE;
        away = isClockwise ? COUNTERCLOCKWISE : CLOCKWISE;
    }

    @Override
    public boolean goOn() {
        if (lookLeft > 0) {
            lookLeft--;
            if (surface.isWetBeside(lookX, lookZ, away[direction])) {
                lookX += Sides.DX[away[direction]];
                lookZ += Sides.DZ[away[direction]];
                return true;
            }
            lookLeft = 0;
        }
        if (!isAtShore && !surface.isWetBeside(x, z, direction)) {
            isAtShore = true;
            direction = away[direction];
        }
        if (isAtShore && !turnAlongShore()) {
            return false;
        }
        step();
        return true;
    }

    /** @return {@code false} if there is no liquid on any side */
    private boolean turnAlongShore() {
        if (surface.isWetBeside(x, z, towards[direction])) {
            direction = towards[direction];
            return true;
        }
        for (int turn = 0; turn < Sides.COUNT; turn++) {
            if (surface.isWetBeside(x, z, direction)) {
                return true;
            }
            direction = away[direction];
        }
        return false;
    }

    private void step() {
        x += Sides.DX[direction];
        z += Sides.DZ[direction];
        lookX = x;
        lookZ = z;
        gone++;
        if (isAtShore && gone % BLOCKS_BETWEEN_LOOKS == 0) {
            lookLeft = LOOK_BLOCKS;
        }
    }

    @Override
    public int x() {
        return lookX;
    }

    @Override
    public int z() {
        return lookZ;
    }

    @Override
    public int gone() {
        return gone;
    }
}
