package com.snellefiets.daywaterflows.sealing;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import com.snellefiets.daywaterflows.flow.IRuleWorld;

/**
 * What a search has already read. It asks for the same blocks very often, and in the world every question is expensive.
 * Only holds as long as nothing changes.
 */
final class BlockCache {

    /** A cube of 32 by 32 by 32 blocks. What lies farther apart shares a place. */
    private static final int BITS = 5;
    private static final int MASK = (1 << BITS) - 1;
    private static final int SIZE = 1 << 3 * BITS;

    private final long[] positions = new long[SIZE];
    private final byte[] levels = new byte[SIZE];
    /** Which search the entry comes from. That way nobody has to delete anything. */
    private final int[] searches = new int[SIZE];
    private int search;
    private IRuleWorld world;

    /** From now on everything is unknown. */
    void begin(IRuleWorld newWorld) {
        world = newWorld;
        search++;
    }

    /** As in {@link IRuleWorld#level}. */
    int level(long pos) {
        int x = CoordinatePacker.unpackX(pos);
        int y = CoordinatePacker.unpackY(pos);
        int z = CoordinatePacker.unpackZ(pos);
        int slot = x & MASK | (z & MASK) << BITS | (y & MASK) << 2 * BITS;
        if (searches[slot] != search || positions[slot] != pos) {
            searches[slot] = search;
            positions[slot] = pos;
            levels[slot] = (byte) world.level(x, y, z);
        }
        return levels[slot];
    }

    boolean isWall(long pos) {
        return level(pos) == IRuleWorld.WALL;
    }
}
