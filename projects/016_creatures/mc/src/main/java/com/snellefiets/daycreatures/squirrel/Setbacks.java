package com.snellefiets.daycreatures.squirrel;

import com.snellefiets.daycreatures.tree.Tree;

/** What did not work lately, so that it does not try the same thing again and again. */
final class Setbacks {

    static final int UNREACHABLE_TICKS = 60 * 20;
    /** After so many in a row it does not try to get out of a tree by climbing any more. */
    static final int MOST = 4;

    /** The tree it is on its way to. */
    private Tree heading;
    /** It did not get to this one. */
    private Tree unreachable;
    private int unreachableUntil;
    private int inARow;

    /** From now on a failure is the fault of this tree. */
    void setOut(Tree tree) {
        heading = tree;
    }

    /** It has something else in mind. */
    void forget() {
        heading = null;
    }

    /** @param now in ticks */
    void failed(int now) {
        inARow++;
        if (heading != null) {
            unreachable = heading;
            unreachableUntil = now + UNREACHABLE_TICKS;
        }
        heading = null;
    }

    /** It got on, so everything before does not matter any more. */
    void gotOn() {
        inARow = 0;
    }

    boolean areTooMany() {
        return inARow >= MOST;
    }

    /** Did it not get to this tree a moment ago? */
    boolean avoids(Tree tree, int now) {
        return now < unreachableUntil && tree.sameAs(unreachable);
    }
}
