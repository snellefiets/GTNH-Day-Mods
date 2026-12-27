package com.snellefiets.daylift.ride;

/** The four keys for driving. The number goes to the client. */
public enum Key {

    W,
    S,
    A,
    D;

    boolean isForwardOrBack() {
        return this == W || this == S;
    }

    /** @param value 1, -1 or 0 for none, the way Minecraft reports the keys: forward and left are positive */
    static Key forward(int value) {
        if (value == 0) return null;
        return value > 0 ? W : S;
    }

    static Key side(int value) {
        if (value == 0) return null;
        return value > 0 ? A : D;
    }
}
