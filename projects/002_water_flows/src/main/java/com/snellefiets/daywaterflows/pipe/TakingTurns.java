package com.snellefiets.daywaterflows.pipe;

/** Hands out liquid to several sides. Every time another one is first, so that all of them get something. */
final class TakingTurns {

    interface Side {

        /** @return L it has taken of these, 0 also if nothing is connected there */
        int take(int side, int liters);
    }

    private final int sides;
    private int first;

    TakingTurns(int sides) {
        this.sides = sides;
    }

    /** @return this many L are gone now */
    int handOut(int liters, Side taker) {
        int left = liters;
        for (int i = 0; i < sides && left > 0; i++) {
            left -= taker.take((first + i) % sides, left);
        }
        first = (first + 1) % sides;
        return liters - left;
    }
}
