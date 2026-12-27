package com.snellefiets.daylightball;

/** The age of the ball in ticks. It starts over in time, so the ball never expires. Pure math, without Minecraft. */
final class EndlessAge {

    /**
     * One minute, an item expires after five. Divisible by four, because ArchaicFix moves dropped items only every
     * fourth
     * tick and reads from the age when.
     */
    private static final int RESTART_TICKS = 1200;

    private EndlessAge() {}

    static int startOverInTime(int age) {
        return age % RESTART_TICKS;
    }
}
