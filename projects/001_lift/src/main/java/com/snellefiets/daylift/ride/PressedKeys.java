package com.snellefiets.daylift.ride;

/** What the rider holds down, the way Minecraft reports it. */
public final class PressedKeys {

    public static final PressedKeys NONE = new PressedKeys(0, 0, false);

    /** 1 for W, -1 for S, otherwise 0. */
    public final int forward;
    /** 1 for A, -1 for D, otherwise 0. */
    public final int side;
    public final boolean shift;

    /** Of forward and side only the sign counts. */
    public PressedKeys(int forward, int side, boolean shift) {
        this.forward = Integer.signum(forward);
        this.side = Integer.signum(side);
        this.shift = shift;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PressedKeys keys && keys.forward == forward && keys.side == side && keys.shift == shift;
    }

    @Override
    public int hashCode() {
        return (forward * 3 + side) * 2 + (shift ? 1 : 0);
    }

    @Override
    public String toString() {
        return "forward " + forward + " side " + side + (shift ? " shift" : "");
    }
}
