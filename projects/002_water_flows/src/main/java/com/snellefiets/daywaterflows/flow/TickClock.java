package com.snellefiets.daywaterflows.flow;

import java.util.function.IntSupplier;
import java.util.function.LongSupplier;

/**
 * The time limit for everything the mod calculates in one tick. Each part asks it before every block. If the time is
 * up, it goes on at the same place in the next tick.
 */
public final class TickClock {

    /** It stops a little early so that the last block still fits. */
    private static final double STOP_AT = 0.9;
    /**
     * This early in the tick even something that takes longer than the whole time may begin. Otherwise it would never
     * get a turn.
     */
    private static final double EARLY = 0.2;
    /** The average covers this many ticks. */
    private static final int AVERAGED = 100;
    private static final double NANOS_PER_MILLI = 1e6;

    private final LongSupplier time;
    private final IntSupplier microseconds;
    private long allowed;
    private long start;
    private long deadline;

    private final long[] durations = new long[AVERAGED];
    private int ticks;
    private long highest;

    /**
     * @param time         in nanoseconds, in the game {@link System#nanoTime}
     * @param microseconds this long a tick may take. It is asked anew every tick
     */
    public TickClock(LongSupplier time, IntSupplier microseconds) {
        this.time = time;
        this.microseconds = microseconds;
    }

    public void begin() {
        allowed = (long) (microseconds.getAsInt() * 1000L * STOP_AT);
        start = time.getAsLong();
        until(1);
    }

    /** Whoever gets a turn now may calculate until this much of the whole time is used. */
    public void until(double share) {
        deadline = start + (long) (allowed * share);
    }

    public boolean isUp() {
        return time.getAsLong() - deadline >= 0;
    }

    /**
     * Something that cannot be interrupted: Does it still fit into this tick? Here the whole time counts and not only
     * the own share.
     */
    public boolean hasTimeFor(long nanos) {
        long used = time.getAsLong() - start;
        return used + nanos <= allowed || used <= (long) (allowed * EARLY);
    }

    /** In nanoseconds, only for comparing. */
    public long now() {
        return time.getAsLong();
    }

    public void end() {
        long elapsed = time.getAsLong() - start;
        durations[ticks % AVERAGED] = elapsed;
        ticks++;
        highest = Math.max(highest, elapsed);
    }

    // Check command, everything in milliseconds -----------------------------------------------

    public double last() {
        return ticks == 0 ? 0 : durations[(ticks - 1) % AVERAGED] / NANOS_PER_MILLI;
    }

    public double average() {
        long sum = 0;
        for (long elapsed : durations) {
            sum += elapsed;
        }
        return ticks == 0 ? 0 : sum / NANOS_PER_MILLI / Math.min(ticks, AVERAGED);
    }

    /** The highest value since someone last asked for it. */
    public double highest() {
        double previous = highest / NANOS_PER_MILLI;
        highest = 0;
        return previous;
    }
}
