package com.snellefiets.daylift.track;

import net.minecraftforge.common.util.ForgeDirection;

/**
 * An end of a rail: on which face of the block the scaffold lies and to which side it runs out. Two parts are connected
 * if their ends are opposite each other on the same face.
 */
public final class RailEnd {

    public final ForgeDirection face;
    public final ForgeDirection direction;

    public RailEnd(ForgeDirection face, ForgeDirection direction) {
        this.face = face;
        this.direction = direction;
    }

    /** The end that the block next door has to have for this. */
    public RailEnd counterpart() {
        return new RailEnd(face, direction.getOpposite());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof RailEnd end && end.face == face && end.direction == direction;
    }

    @Override
    public int hashCode() {
        return face.ordinal() * 7 + direction.ordinal();
    }

    @Override
    public String toString() {
        return face + ">" + direction;
    }
}
