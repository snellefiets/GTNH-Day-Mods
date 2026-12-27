package com.snellefiets.daylib.api;

/** What a task has to do in one Tickbreak. The game stands still, so it may change the world as usual. */
public interface ITickbreakWork {

    /** How much there is to do, for the bar and the numbers. With 0 the task does not appear in the window. */
    int total();

    /** How much of it is done. */
    int done();

    /**
     * Does a part of the work, less than 20 ms if possible, so that the bar moves smoothly. It is called until it says
     * that everything is done, and the game stands still until then. So it has to say so at some point, even if
     * something goes wrong. A task that works for 30 seconds is named in the log, but never stopped.
     *
     * @return whether everything is done
     */
    boolean step();
}
