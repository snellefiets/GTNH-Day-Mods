package com.snellefiets.daycreatures.mind;

/** When an animal sleeps. */
public enum Rhythm {

    /** As soon as it gets dark. */
    NIGHT,
    /** Only once it is really dark, so it is still out in the evening. */
    LATE,
    /** As long as it is light. */
    DAY,
    /** Never for long. */
    NEVER;

    // Minecraft's time of day
    private static final long DARK = 15000;
    private static final long MORNING = 23000;
    private static final long WHOLE_DAY = 24000;

    /** @param time of the world, any day */
    public boolean sleeps(boolean isDaytime, long time) {
        switch (this) {
            case NIGHT:
                return !isDaytime;
            case DAY:
                return isDaytime;
            case LATE:
                return time % WHOLE_DAY >= DARK && time % WHOLE_DAY < MORNING;
            default:
                return false;
        }
    }
}
