package com.snellefiets.daycreatures.bird;

import java.util.Random;

/** Why a bird sets out, and how many ticks it takes to do so. */
enum Errand {

    /** Somebody has come too close. */
    FLEE(0, 6),
    /** To where somebody has told it to go. */
    ORDER(0, 0),
    /** Off and away, together with the others. */
    LEAVE(0, 20),
    /** To what somebody has left. */
    FEAST(0, 60),
    /** To a tree for the night. */
    SLEEP(0, 200),
    /** To where the first one of the troop went. */
    FOLLOW(20, 100),
    /** Somewhere else, as the first one. */
    MOVE(0, 0);

    private final int least;
    private final int most;

    Errand(int least, int most) {
        this.least = least;
        this.most = most;
    }

    int delay(Random random) {
        return least + random.nextInt(most - least + 1);
    }
}
