package com.snellefiets.daycreatures.mind;

/** Which way to go if there are too many. */
public final class Drift {

    private Drift() {}

    /**
     * @param own     a direction only this animal has, used if the others sit in the very same place
     * @param others  x and z of the others of its kind
     * @param homes   x and z of the homes of the players
     * @param heading the direction it is already going, or {@code null}
     * @param twist   in degrees, turns it off to one side
     * @return x and z of a step one block long
     */
    public static double[] direction(double x, double z, double[] own, Iterable<double[]> others,
        Iterable<double[]> homes, double[] heading, double twist) {
        double sumX = 0;
        double sumZ = 0;
        for (double[] other : others) {
            double dx = x - other[0];
            double dz = z - other[1];
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance > Weights.SEES_OTHERS) continue;
            boolean same = distance < 1;
            double push = Weights.FROM_OTHERS / Math.max(1, distance);
            sumX += (same ? own[0] : dx / distance) * push;
            sumZ += (same ? own[1] : dz / distance) * push;
        }
        for (double[] home : homes) {
            double dx = x - home[0];
            double dz = z - home[1];
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance > Weights.SHUNS_HOMES || distance < 0.1) continue;
            sumX += dx / distance * Weights.FROM_HOMES;
            sumZ += dz / distance * Weights.FROM_HOMES;
        }
        if (heading != null) {
            sumX += heading[0] * Weights.ONWARD;
            sumZ += heading[1] * Weights.ONWARD;
        }
        double length = Math.sqrt(sumX * sumX + sumZ * sumZ);
        if (length < 1e-3) return own.clone();
        double angle = Math.atan2(sumZ, sumX) + Math.toRadians(twist);
        return new double[] { Math.cos(angle), Math.sin(angle) };
    }

    /** Would it be closer to one of the homes there than it is now? Rather out into the open than that. */
    public static boolean closerToHome(double x, double z, double toX, double toZ, Iterable<double[]> homes) {
        for (double[] home : homes) {
            double now = Math.hypot(x - home[0], z - home[1]);
            if (now <= Weights.SHUNS_HOMES && Math.hypot(toX - home[0], toZ - home[1]) <= now) return true;
        }
        return false;
    }
}
