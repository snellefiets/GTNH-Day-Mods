package com.snellefiets.daydiningtable.food;

/** What is going on at the table right now. The server sends the number, so the order applies on both sides. */
public enum MealState {
    /** Not started yet or stopped. */
    IDLE,
    EATING,
    FULL,
    EMPTY,
    /** There is something, but none of it fills you up right now. */
    NOTHING_HELPS,
    /** Everything that still helps gives more than fits into the hunger. */
    TOO_BIG
}
