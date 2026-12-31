package com.snellefiets.daycreatures.ground;

/**
 * Stops an animal at an edge from which it would not get up again, on the ground as well as in the middle of a leap.
 */
final class Edge {

    /** What is below the animal. */
    interface Ground {

        /** How high it is if the animal moves by this much, {@link #NONE} if there is nothing above {@code lowest}. */
        double below(double dx, double dz, double lowest);
    }

    /** What carries the animal right now. */
    enum Support {
        GROUND,
        /** In the water or in the mud there is no edge. */
        LIQUID,
        NOTHING
    }

    static final double NONE = Double.NEGATIVE_INFINITY;
    /** Whoever stands on a thin layer goes down a bit more than one block. In blocks. */
    private static final double ROUNDED = 0.25;
    /** So much shorter it tries the step each time, in blocks. */
    private static final double SHORTER = 0.05;

    private final Ground ground;
    private final double deepest;
    /** The height of the ground it came over last. */
    private double level = NONE;

    /** @param deepestStep so many blocks down it gets up again */
    Edge(Ground ground, int deepestStep) {
        this.ground = ground;
        deepest = deepestStep + ROUNDED;
    }

    /** From here on it falls, no matter where to. */
    void letGo() {
        level = NONE;
    }

    /**
     * @param feet how high it is now
     * @return the part of this step it may take, as x and z
     */
    double[] hold(double dx, double dz, double feet, Support support) {
        if (support == Support.LIQUID) letGo();
        if (support == Support.GROUND) level = feet;
        double lowest = level - deepest;
        if (feet < lowest) letGo();
        if (level == NONE) return new double[] { dx, dz };
        while (dx != 0 && ground.below(dx, 0, lowest) == NONE) dx = shorter(dx);
        while (dz != 0 && ground.below(0, dz, lowest) == NONE) dz = shorter(dz);
        while (dx != 0 && dz != 0 && ground.below(dx, dz, lowest) == NONE) {
            dx = shorter(dx);
            dz = shorter(dz);
        }
        // Down a slope the ground gets lower while it is in the air
        double below = ground.below(dx, dz, lowest);
        if (below != NONE) level = below;
        return new double[] { dx, dz };
    }

    private static double shorter(double step) {
        return Math.abs(step) <= SHORTER ? 0 : step - Math.copySign(SHORTER, step);
    }
}
