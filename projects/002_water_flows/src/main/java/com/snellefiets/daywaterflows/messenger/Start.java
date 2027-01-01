package com.snellefiets.daywaterflows.messenger;

import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.Surface;

/** A block at the surface that is not full. */
final class Start {

    final Surface surface;
    final int x;
    final int z;
    final int level;

    Start(IRuleWorld world, int x, int y, int z) {
        surface = new Surface(world, y);
        this.x = x;
        this.z = z;
        level = surface.level(x, z);
    }
}
