package com.snellefiets.daycreatures.goose;

import java.util.Random;

/** Decides when the next flock of wild geese comes. */
final class FlockTimer {

    static final int DAY = 24000;
    /** No break is shorter or longer than these parts of the average. */
    private static final double SHORTEST = 2 / 3.0;
    private static final double LONGEST = 4 / 3.0;

    private final Random random;
    private long waited;
    /** Part of the average break that has to pass. The first one may be short, not everybody plays for hours. */
    private double part;

    FlockTimer(Random random) {
        this.random = random;
        part = random.nextDouble();
    }

    /**
     * Call once per tick.
     *
     * @param days   on average between two flocks, 0 if there shall be none
     * @param canFly whether it is day and dry
     * @return whether a flock comes now
     */
    boolean tick(int days, boolean canFly) {
        if (days <= 0) {
            waited = 0;
            return false;
        }
        waited++;
        if (!canFly || waited < part * days * DAY) return false;
        waited = 0;
        part = SHORTEST + random.nextDouble() * (LONGEST - SHORTEST);
        return true;
    }
}
