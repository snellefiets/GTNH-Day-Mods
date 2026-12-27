package com.snellefiets.daylift.track;

import net.minecraftforge.common.util.ForgeDirection;

/** A block in the world. */
public final class BlockPos {

    public final int x;
    public final int y;
    public final int z;

    public BlockPos(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public BlockPos plus(ForgeDirection direction) {
        return new BlockPos(x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof BlockPos pos && pos.x == x && pos.y == y && pos.z == z;
    }

    @Override
    public int hashCode() {
        return (x * 31 + z) * 31 + y;
    }

    @Override
    public String toString() {
        return x + " " + y + " " + z;
    }
}
