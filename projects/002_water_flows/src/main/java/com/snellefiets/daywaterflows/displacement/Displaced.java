package com.snellefiets.daywaterflows.displacement;

/** Something that has just had to give way. */
final class Displaced {

    /** This level never occurs. So nobody can have put anything back. */
    static final int NOTHING_BEFORE = -1;

    final LeftoverSpot place;
    final int steps;
    /** This many steps were there. */
    final int before;
    /** The ice that is there instead disappears again. */
    final boolean isFrozen;

    Displaced(LeftoverSpot place, int steps, int before, boolean isFrozen) {
        this.place = place;
        this.steps = steps;
        this.before = before;
        this.isFrozen = isFrozen;
    }
}
