package com.snellefiets.dayoutfitchest.window;

/** What the window says after a button was pressed. The server sends the number. */
public enum Hint {
    NONE,
    /** Not everything went in. */
    CHEST_FULL,
    /** Not everything came out. */
    NO_ROOM
}
