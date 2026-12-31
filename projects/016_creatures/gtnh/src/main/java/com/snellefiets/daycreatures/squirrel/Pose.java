package com.snellefiets.daycreatures.squirrel;

/** How the animal holds itself. The server sends it to the players, the model draws it. */
public enum Pose {

    /** On all fours, standing or running. */
    RUN,
    SIT,
    /** Sitting with a nut in its paws. */
    NIBBLE,
    /** Flat on the bark, nose to the sky. */
    CLIMB_UP,
    /** Flat on the bark, nose to the ground. */
    CLIMB_DOWN,
    LEAP,
    SLEEP,
    /** Both paws in the ground. */
    DIG;

    private static final Pose[] ALL = values();

    public static Pose of(int number) {
        return ALL[number >= 0 && number < ALL.length ? number : 0];
    }

    public boolean climbing() {
        return this == CLIMB_UP || this == CLIMB_DOWN;
    }
}
