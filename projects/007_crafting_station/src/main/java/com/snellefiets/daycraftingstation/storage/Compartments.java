package com.snellefiets.daycraftingstation.storage;

/** Which compartments of a drawer or barrel something may go into. */
public enum Compartments {
    /** Only those that already hold this item. */
    STARTED,
    /** After that the empty ones too. */
    ALL
}
