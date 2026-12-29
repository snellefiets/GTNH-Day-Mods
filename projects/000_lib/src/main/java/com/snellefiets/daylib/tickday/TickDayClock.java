package com.snellefiets.daylib.tickday;

import com.snellefiets.daylib.api.TickDay;

/** Counts down to the next Tick Day. Pure arithmetic, it knows nothing about the game. */
public final class TickDayClock {

    enum Due {
        NOTHING,
        /** Time to ask the tasks whether they have work, and to warn the players. */
        WARNING,
        TICK_DAY
    }

    static final int TICKS_PER_SECOND = 20;

    private int ticksLeft = TickDay.LENGTH;
    /** The tasks were already asked before this Tick Day. */
    private boolean asked;

    /**
     * One played tick. Without a player it is not called.
     *
     * @param isPreviousFinished otherwise the next Tick Day waits
     */
    Due tick(boolean isPreviousFinished) {
        if (ticksLeft > 0) ticksLeft--;
        if (!asked && ticksLeft <= TickDay.WARNING) {
            asked = true;
            return Due.WARNING;
        }
        return ticksLeft == 0 && isPreviousFinished ? Due.TICK_DAY : Due.NOTHING;
    }

    /** As soon as a Tick Day begins, so that the time for the work does not count. */
    void restart() {
        set(TickDay.LENGTH);
    }

    void set(int ticks) {
        ticksLeft = ticks;
        asked = false;
    }

    /** Without a warning, in the next tick. */
    void force() {
        set(0);
        asked = true;
    }

    void load(int ticks) {
        set(Math.max(0, Math.min(ticks, TickDay.LENGTH)));
        asked = ticksLeft <= TickDay.WARNING;
    }

    public int ticksLeft() {
        return ticksLeft;
    }

    int secondsLeft() {
        return toSeconds(ticksLeft);
    }

    /** Rounded up, so that a countdown only shows 0 once it is over. */
    public static int toSeconds(int ticks) {
        return (ticks + TICKS_PER_SECOND - 1) / TICKS_PER_SECOND;
    }
}
