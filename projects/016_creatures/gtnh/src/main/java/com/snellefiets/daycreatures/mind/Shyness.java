package com.snellefiets.daycreatures.mind;

/** Decides whether a human comes too close to an animal that keeps its distance. */
public final class Shyness {

    /** Whoever sneaks always gets close enough to use a name tag, in blocks. */
    private static final double REACH = 2.5;

    /** In blocks, as long as the human walks or stands. */
    private final double distance;

    public Shyness(double distance) {
        this.distance = distance;
    }

    /** @param pace blocks per tick, no matter if on foot, riding or flying */
    public boolean scares(double distance, double pace, boolean sprinting, boolean sneaking) {
        return distance < keptDistance(sprinting || pace > Weights.RUNNING_PACE, sneaking);
    }

    private double keptDistance(boolean running, boolean sneaking) {
        if (running) return distance * 2;
        return sneaking ? Math.min(REACH, distance / 2) : distance;
    }

    /** The way a human seems to move who stands still. */
    public static boolean isStanding(double pace) {
        return pace <= Weights.STANDING_PACE;
    }
}
