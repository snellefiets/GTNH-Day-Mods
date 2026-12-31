package com.snellefiets.daycreatures.seat;

/** A place where a bird can stand. */
public final class Seat {

    public enum Kind {
        /** On something a human has built, where it goes down beside it. */
        BUILT,
        /** On a treetop or a rock, where it goes down beside it. */
        NATURAL,
        GROUND,
        /** Hidden in the leaves of a crown. */
        CROWN
    }

    /** Where the feet are. */
    public final double x;
    public final double y;
    public final double z;
    public final Kind kind;
    /** How many blocks it goes down beside it. */
    public final int drop;

    public Seat(double[] feet, Kind kind, int drop) {
        x = feet[0];
        y = feet[1];
        z = feet[2];
        this.kind = kind;
        this.drop = drop;
    }

    public int columnX() {
        return (int) Math.floor(x);
    }

    public int columnZ() {
        return (int) Math.floor(z);
    }

    /** On level ground. */
    public double distance(double fromX, double fromZ) {
        return Math.hypot(x - fromX, z - fromZ);
    }

    @Override
    public String toString() {
        return String.format("%s at %.2f %.2f %.2f, drop %d", kind, x, y, z, drop);
    }
}
