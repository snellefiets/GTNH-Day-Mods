package com.snellefiets.daycreatures.life;

/**
 * What can become of an animal in one round. Saved worlds store the position in this list, so new ones go to its end.
 */
public enum Decision {
    STAY,
    /** It gets a new home. */
    MOVE_ON,
    /** It goes to see another one, and home again afterwards. */
    SEEK,
    YOUNG,
    DIE
}
