package com.snellefiets.daywaterflows.messenger;

/** Where messengers can set off from. */
interface IStarts {

    /** The chunks may have changed since the last messengers set off. */
    void refresh();

    /** Looks into one random column. {@code null} if there is no liquid in it, or if it is full. */
    Start pick();
}
