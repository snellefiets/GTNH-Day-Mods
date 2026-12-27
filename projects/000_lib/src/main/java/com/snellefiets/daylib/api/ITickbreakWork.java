package com.snellefiets.daylib.api;

/** What a task has to do in one Tickbreak. The game stands still, so it may change the world as usual. */
public interface ITickbreakWork {

    /** How much there is to do, for the bar and the numbers. With 0 the task does not appear in the window. */
    int total();

    /** How much of it is done. */
    int done();

    /**
     * Does a part of the work, less than 20 ms if possible, so that the bar moves smoothly.
     *
     * @return whether everything is done
     */
    boolean step();
}
