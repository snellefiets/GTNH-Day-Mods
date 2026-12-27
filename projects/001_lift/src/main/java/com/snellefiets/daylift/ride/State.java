package com.snellefiets.daylift.ride;

/** What the platform is doing right now. The number is in the save: new states are only added at the end. */
public enum State {

    STANDING,
    /** The rider is holding a key. */
    DRIVING,
    /** After releasing, on the way to the stop. */
    COASTING,
    /** Without steam, slowly on the way to the nearest button that can be reached without going up. */
    SINKING,
    /** On the way to a button, without a rider. */
    CALLED;

    static State of(int index) {
        return index >= 0 && index < values().length ? values()[index] : STANDING;
    }
}
