package com.snellefiets.daywaterflows.messenger;

import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.Sides;

/** The surface of one liquid at one height. */
final class Surface {

    final IRuleWorld world;
    final int y;

    Surface(IRuleWorld world, int y) {
        this.world = world;
        this.y = y;
    }

    int level(int x, int z) {
        return world.level(x, y, z);
    }

    /** Is there liquid here with none of it above? */
    boolean isWet(int x, int z) {
        return level(x, z) > 0 && world.level(x, y + 1, z) <= 0;
    }

    boolean isWetBeside(int x, int z, int side) {
        return isWet(x + Sides.DX[side], z + Sides.DZ[side]);
    }
}
