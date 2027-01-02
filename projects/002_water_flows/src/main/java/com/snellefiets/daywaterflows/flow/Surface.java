package com.snellefiets.daywaterflows.flow;

/** The surface of one liquid at one height. */
public final class Surface {

    public final IRuleWorld world;
    public final int y;

    public Surface(IRuleWorld world, int y) {
        this.world = world;
        this.y = y;
    }

    public int level(int x, int z) {
        return world.level(x, y, z);
    }

    /** Is there liquid here with none of it above? */
    public boolean isWet(int x, int z) {
        return level(x, z) > 0 && world.level(x, y + 1, z) <= 0;
    }

    public boolean isWetBeside(int x, int z, int side) {
        return isWet(x + Sides.DX[side], z + Sides.DZ[side]);
    }
}
