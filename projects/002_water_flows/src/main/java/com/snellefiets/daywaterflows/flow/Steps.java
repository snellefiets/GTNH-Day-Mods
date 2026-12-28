package com.snellefiets.daywaterflows.flow;

/** How much goes from one block into another. Nothing here depends on the game. */
final class Steps {

    private Steps() {}

    /** @return this many of the wanted steps can move from here to there */
    static int moving(int here, int there, int wanted) {
        return Math.max(0, Math.min(here, fitting(there, wanted)));
    }

    /** @return this many of the steps still fit in there */
    static int fitting(int there, int steps) {
        return there == IRuleWorld.WALL ? 0 : Math.min(IRuleWorld.FULL - there, steps);
    }
}
