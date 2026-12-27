package com.snellefiets.daylift.ride;

/**
 * The rules of the ride, only with numbers along a {@link Route} and without Minecraft. A place is a position on it, a
 * speed is blocks per tick.
 */
public final class RideRules {

    public static final int TICKS_PER_SECOND = 20;

    /**
     * Where the platform is on the server and where the client shows it may be this far apart. That is almost 2 seconds
     * of riding, a game can hang that long at times, for example when it saves the world.
     */
    public static final double MAX_LAG = 16.0;

    /** This much steam makes 1 EU, and power units only give whole EU. */
    public static final int LITERS_PER_EU = 2;

    /** The client evens out this much of the distance to the server per tick. */
    private static final double CATCH_UP = 0.1;

    /** Small error that comes from adding up many steps. */
    public static final double TOLERANCE = 1.0E-6;

    private RideRules() {}

    /** The place after one tick, never beyond the target. */
    public static double step(double position, double target, double speed) {
        double rest = target - position;
        return Math.abs(rest) <= speed + TOLERANCE ? target : position + Math.signum(rest) * speed;
    }

    /**
     * The place that the client shows after one tick. It drives like the server and evens out a distance bit by bit. On
     * the way it never shows it going backwards and never behind the target.
     *
     * @param atServer where it should be there after this tick
     * @param speed    0 as long as it waits
     */
    public static double catchUp(double shown, double atServer, double target, double speed) {
        double position = step(shown, target, speed);
        position += (atServer - position) * CATCH_UP;
        if (speed == 0) return position;
        return target > shown ? Math.min(target, Math.max(shown, position))
            : Math.max(target, Math.min(shown, position));
    }

    /** When releasing, it counts where the rider sees it. If that is impossibly far away, the server counts. */
    public static double seen(double atServer, double atRider) {
        return Math.abs(atServer - atRider) <= MAX_LAG ? atRider : atServer;
    }

    /** The usage, rounded to full 40 L/s. */
    public static long euPerTick(int litersPerSecond) {
        return Math.round((double) litersPerSecond / (LITERS_PER_EU * TICKS_PER_SECOND));
    }

    /** It needs this many ticks for a distance in blocks. */
    public static int ticks(double distance, double speed) {
        return (int) Math.ceil(Math.abs(distance) / speed - TOLERANCE);
    }

    public static double perTick(double perSecond) {
        return perSecond / TICKS_PER_SECOND;
    }
}
