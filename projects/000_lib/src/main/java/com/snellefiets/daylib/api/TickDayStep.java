package com.snellefiets.daylib.api;

/** How it goes on after a step of {@link ITickDayWork}. */
public enum TickDayStep {
    /** There is more to do, right now if there is time left in this tick. */
    MORE,
    /** Nothing to do before the next tick. If the world is being closed, the rest is left out. */
    WAIT,
    DONE
}
