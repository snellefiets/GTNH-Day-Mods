package com.snellefiets.daycreatures.mind;

/** How long an animal rests before it tries again to get out of a place without a way out. */
public final class Patience {

    /** So far away from where it was stuck it is free, in blocks. A fence around a tree is smaller than that. */
    private static final double FREE = 16;
    private static final int TRIES = 4;
    private static final int SHORTEST_TICKS = 60 * 20;
    private static final int LONGEST_TICKS = 8 * 60 * 20;

    private boolean stuck;
    private double stuckX;
    private double stuckZ;
    private int failures;
    private int ticks = SHORTEST_TICKS;
    private int restUntil;

    public void failed(double x, double z, int now) {
        if (!stuck) {
            stuck = true;
            stuckX = x;
            stuckZ = z;
        }
        if (++failures < TRIES) return;
        failures = 0;
        restUntil = now + ticks;
        ticks = Math.min(LONGEST_TICKS, ticks * 2);
    }

    /** It got to where it wanted. That alone says nothing, it may be the tree inside the fence. */
    public void arrived(double x, double z) {
        if (!stuck || Math.hypot(x - stuckX, z - stuckZ) <= FREE) return;
        stuck = false;
        failures = 0;
        ticks = SHORTEST_TICKS;
        restUntil = 0;
    }

    /** Until then it puts up with the others, wherever it is. */
    public boolean isResting(int now) {
        return now < restUntil;
    }

    /** In a row, since it last rested. */
    public int failures() {
        return failures;
    }
}
