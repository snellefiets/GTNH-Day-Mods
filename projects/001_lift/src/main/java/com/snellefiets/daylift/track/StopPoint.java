package com.snellefiets.daylift.track;

import net.minecraftforge.common.util.ForgeDirection;

/**
 * A spot where the platform can stand: in front of a face with a scaffold, in the floor above it. So an outer edge has
 * two.
 */
public final class StopPoint {

    public final BlockPos rail;
    public final ForgeDirection face;

    public StopPoint(BlockPos rail, ForgeDirection face) {
        this.rail = rail;
        this.face = face;
    }

    /** The block that the platform is in then. */
    public BlockPos inFront() {
        return rail.plus(face);
    }

    public boolean inFloor() {
        return face == ForgeDirection.UP;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof StopPoint stopPoint && stopPoint.face == face && stopPoint.rail.equals(rail);
    }

    @Override
    public int hashCode() {
        return rail.hashCode() * 7 + face.ordinal();
    }

    @Override
    public String toString() {
        return rail + " " + face;
    }
}
