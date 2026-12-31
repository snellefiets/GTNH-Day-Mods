package com.snellefiets.daycreatures.swim;

/** The course of one dive: down, a stretch along the ground, and up again. */
public final class Dive {

    static final int SHORTEST = 60;
    static final int LONGEST = 120;
    /** It takes this long down and just as long up, in ticks. */
    private static final int SLOPE = 22;

    private final int ticks;

    private Dive(int ticks) {
        this.ticks = ticks;
    }

    /**
     * @param blocks to where it wants to come up
     * @param speed  in blocks per tick
     */
    public static Dive over(double blocks, double speed) {
        int needed = (int) Math.ceil(blocks / speed);
        return new Dive(Math.max(SHORTEST, Math.min(LONGEST, needed)));
    }

    /** @return 0 at the surface, 1 at the ground */
    public double depth(int tick) {
        double slope = Math.min(tick, ticks - tick) / (double) SLOPE;
        double part = Math.max(0, Math.min(1, slope));
        return part * part * (3 - 2 * part);
    }

    public boolean isOver(int tick) {
        return tick >= ticks;
    }
}
