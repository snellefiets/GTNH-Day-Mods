package com.snellefiets.daycreatures.bird;

import java.util.Random;

import com.snellefiets.daycreatures.seat.Seat;

/** One to three birds of one kind that travel together. Only remembered as long as the world runs. */
public final class Troop {

    // All times in ticks
    private static final int SHORTEST_STAY = 3 * 60 * 20;
    private static final int LONGEST_STAY = 8 * 60 * 20;
    private static final int FOREVER = Integer.MAX_VALUE;
    private static final int SHORTEST_BREAK = 10 * 20;
    private static final int LONGEST_BREAK = 60 * 20;

    private final Random random;
    private int stay;
    private int untilMove;
    private long last;

    private int moves;
    private Seat place;

    private int alarms;
    private double[] danger;
    private boolean hasRefuge;

    private double[] heading;

    private Troop(Random random, int stay, int untilMove) {
        this.random = random;
        this.stay = stay;
        this.untilMove = untilMove;
    }

    private static int visit(Random random) {
        return SHORTEST_STAY + random.nextInt(LONGEST_STAY - SHORTEST_STAY + 1);
    }

    /** Comes flying from far away, and moves on after a few minutes. */
    static Troop arriving(Random random) {
        return new Troop(random, visit(random), 0);
    }

    /** Is already there, and moves on after a few minutes. */
    static Troop resting(Random random) {
        return new Troop(random, visit(random), SHORTEST_BREAK);
    }

    /** Stays for good. */
    static Troop resident(Random random) {
        return new Troop(random, FOREVER, SHORTEST_BREAK);
    }

    /**
     * Every member may call this, only the first one in a tick counts.
     *
     * @param isAwake at night the time stands still
     * @param isWet   in the rain it changes its place only half as often
     */
    void tick(long now, boolean isAwake, boolean isWet) {
        if (now == last) return;
        last = now;
        if (!isAwake) return;
        if (stay != FOREVER) stay--;
        if (!isWet || now % 2 == 0) untilMove--;
    }

    boolean wantsToMove() {
        return untilMove <= 0;
    }

    /** One of them has set out to a new place, the others follow. */
    void moveTo(Seat place) {
        this.place = place;
        moves++;
        untilMove = SHORTEST_BREAK + random.nextInt(LONGEST_BREAK - SHORTEST_BREAK + 1);
    }

    /** Goes up with every new place. */
    int moves() {
        return moves;
    }

    Seat place() {
        return place;
    }

    /** One of them was frightened, that is enough. */
    void alarm(double[] danger) {
        this.danger = danger;
        alarms++;
        hasRefuge = false;
    }

    /** Goes up with every fright. */
    int alarms() {
        return alarms;
    }

    /** x, y and z of the last one who frightened them. */
    double[] danger() {
        return danger;
    }

    /** The first one knows where to, the others follow it. */
    void fleeTo(Seat place) {
        moveTo(place);
        hasRefuge = true;
    }

    boolean hasRefuge() {
        return hasRefuge;
    }

    boolean wantsToLeave() {
        return stay <= 0;
    }

    /** @param heading x and z of one block in this direction */
    void leave(double[] heading) {
        if (stay != FOREVER && this.heading == null) this.heading = heading;
    }

    /** Where to, {@code null} as long as it stays. */
    double[] heading() {
        return heading;
    }
}
