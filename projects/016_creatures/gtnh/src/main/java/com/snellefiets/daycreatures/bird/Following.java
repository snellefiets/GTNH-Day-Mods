package com.snellefiets.daycreatures.bird;

/** How one bird keeps up with its troop: where the others went, and whether one of them was frightened. */
final class Following {

    private Troop troop;
    private int moves;
    private int alarms;

    Troop troop() {
        return troop;
    }

    /** What happened before that does not matter to it. */
    void join(Troop troop) {
        this.troop = troop;
        moves = troop.moves();
        alarms = troop.alarms();
    }

    boolean isBehind() {
        return moves != troop.moves();
    }

    void catchUp() {
        moves = troop.moves();
    }

    boolean isAlarmed() {
        return alarms != troop.alarms();
    }

    void calmDown() {
        alarms = troop.alarms();
    }
}
