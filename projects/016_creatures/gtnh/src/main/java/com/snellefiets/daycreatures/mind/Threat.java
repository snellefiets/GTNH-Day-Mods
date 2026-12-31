package com.snellefiets.daycreatures.mind;

/** Decides whether a human is frightening. */
public final class Threat {

    /** Nobody further away than this can frighten an animal, in blocks. */
    public static final double RANGE = Weights.RUNNING_SCARES;

    private Threat() {}

    /**
     * @param distance in blocks
     * @param pace     blocks per tick, no matter if on foot, riding or flying
     */
    public static boolean scares(double distance, double pace, boolean sprinting, boolean sneaking) {
        if (distance < Weights.ANYONE_SCARES) return true;
        if (sprinting || pace > Weights.RUNNING_PACE) return distance < Weights.RUNNING_SCARES;
        return !sneaking && pace > Weights.STANDING_PACE && distance < Weights.WALKING_SCARES;
    }
}
