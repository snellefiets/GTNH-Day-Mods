package com.snellefiets.daylib.tickday;

/**
 * How much of a tick the tasks may use. Whatever a long step takes too much is missing in the next ticks, so the
 * average stays the same. Pure arithmetic, it knows nothing about the game.
 */
final class TimeAccount {

    static final long NANOS_PER_TICK = 2_000_000;
    /** Never nothing, otherwise the work would not get finished on a slow server. */
    static final long NANOS_PER_SLOW_TICK = NANOS_PER_TICK / 4;
    /** A tick has 50 ms. From here on the server hardly keeps up. */
    static final long SLOW_TICK_NANOS = 45_000_000;

    private long balance;

    /** @param averageTickNanos how long the last ticks took */
    void beginTick(double averageTickNanos) {
        long income = averageTickNanos > SLOW_TICK_NANOS ? NANOS_PER_SLOW_TICK : NANOS_PER_TICK;
        balance = Math.min(balance + income, income);
    }

    boolean hasTime() {
        return balance > 0;
    }

    void spend(long nanos) {
        balance -= nanos;
    }
}
