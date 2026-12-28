package com.snellefiets.daylib.api;

/** A rectangle seen from above, from the lowest to the highest block, both included. */
public final class BlockArea {

    public final int minX;
    public final int minZ;
    public final int maxX;
    public final int maxZ;

    public BlockArea(int minX, int minZ, int maxX, int maxZ) {
        this.minX = minX;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxZ = maxZ;
    }

    public static BlockArea around(int x, int z, int blocks) {
        return new BlockArea(x - blocks, z - blocks, x + blocks, z + blocks);
    }

    /** The same rectangle with this many more blocks on every side. */
    public BlockArea grow(int blocks) {
        return new BlockArea(minX - blocks, minZ - blocks, maxX + blocks, maxZ + blocks);
    }

    public boolean contains(int x, int z) {
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }
}
