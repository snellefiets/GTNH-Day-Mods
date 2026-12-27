package com.snellefiets.daylib.tickbreak;

/** Makes the players wait while the tasks run, and shows them how far it is. Called on the server thread. */
public interface TickbreakHold {

    /** Returns as soon as nothing moves any more. */
    void begin(TickbreakProgress first);

    void show(TickbreakProgress progress);

    /** Waits, so that the window can be read. */
    void rest(long millis);

    /** The game goes on. */
    void end();
}
