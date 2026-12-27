package com.snellefiets.daylib.tickbreak;

import com.snellefiets.daylib.api.Tickbreak;

/** Counts down to the next Tickbreak. Pure arithmetic, it knows nothing about the game. */
public final class TickbreakClock {

    enum Due {
        NOTHING,
        /** Time to ask the tasks whether they have work, and to warn the players. */
        WARNING,
        TICKBREAK
    }

    static final int TICKS_PER_SECOND = 20;

    private int ticksLeft = Tickbreak.LENGTH;
    /** The tasks were already asked before this Tickbreak. */
    private boolean asked;
    private boolean announced;
    private boolean forced;

    /** One played tick. Without a player it is not called. */
    Due tick(boolean playersReady) {
        if (ticksLeft > 0) ticksLeft--;
        if (!asked && ticksLeft <= Tickbreak.WARNING) {
            asked = true;
            return Due.WARNING;
        }
        return ticksLeft == 0 && playersReady ? Due.TICKBREAK : Due.NOTHING;
    }

    /** After a Tickbreak. */
    void restart() {
        set(Tickbreak.LENGTH);
    }

    void set(int ticks) {
        ticksLeft = ticks;
        asked = false;
        announced = false;
        forced = false;
    }

    /** Without a warning, in the next tick. */
    void force() {
        set(0);
        asked = true;
        forced = true;
    }

    void load(int ticks, boolean announced) {
        set(Math.max(0, Math.min(ticks, Tickbreak.LENGTH)));
        asked = ticksLeft <= Tickbreak.WARNING;
        this.announced = announced;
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

    /** At least one task said that it has work. */
    boolean isAnnounced() {
        return announced;
    }

    void setAnnounced(boolean announced) {
        this.announced = announced;
    }

    boolean isForced() {
        return forced;
    }
}
