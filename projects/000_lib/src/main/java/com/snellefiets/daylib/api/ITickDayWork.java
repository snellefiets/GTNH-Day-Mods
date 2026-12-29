package com.snellefiets.daylib.api;

import net.minecraft.util.IChatComponent;

/**
 * What a task has to do on one Tick Day. The game goes on between two steps, so check again before every change whether
 * what you know is still true. Whoever gives up after some time counts the time spent working or the ticks, not the
 * time on the clock.
 */
public interface ITickDayWork {

    /**
     * Does a small part of the work, 2 ms at most if possible, because nobody can interrupt it. It is called until it
     * says {@link TickDayStep#DONE}. A task that has worked for 30 seconds is named in the log and goes on. One that
     * says {@link TickDayStep#WAIT} for a whole Tick Day is given up.
     */
    TickDayStep step();

    /**
     * Asked once when everything is done, for example "Plants: 412 got fluid, 68 found none". The time it took is
     * added. Say what has happened, but not where.
     *
     * @return {@code null} if there is nothing to tell
     */
    IChatComponent result();
}
