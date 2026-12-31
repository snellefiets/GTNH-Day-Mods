package com.snellefiets.daycreatures.swim;

/** Where to come up again, for an animal that dives away from somebody. */
public final class Hideaway {

    /** The water around it. */
    public interface Lake {

        /** @return so many blocks it gets under water in this direction, up to a place where it can come up */
        double open(double angle, double furthest);
    }

    private static final double FURTHEST = 18;
    private static final int DIRECTIONS = 16;

    private Hideaway() {}

    /**
     * @param from   x and z
     * @param danger x and z
     * @return x and z, as far away from the danger as the water allows, or right here
     */
    public static double[] choose(double[] from, double[] danger, Lake lake) {
        double away = Math.atan2(from[1] - danger[1], from[0] - danger[0]);
        double[] best = from;
        double most = distance(from, danger);
        for (int i = 0; i < DIRECTIONS; i++) {
            double angle = away + Math.PI * 2 * i / DIRECTIONS;
            double open = lake.open(angle, FURTHEST);
            double[] there = { from[0] + Math.cos(angle) * open, from[1] + Math.sin(angle) * open };
            double distance = distance(there, danger);
            if (distance <= most) continue;
            most = distance;
            best = there;
        }
        return best;
    }

    private static double distance(double[] a, double[] b) {
        return Math.hypot(a[0] - b[0], a[1] - b[1]);
    }
}
