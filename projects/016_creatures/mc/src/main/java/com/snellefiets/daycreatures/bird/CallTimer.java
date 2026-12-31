package com.snellefiets.daycreatures.bird;

import java.util.Random;

/** Decides when one hears a bird. Never two at once, and none of them all the time. */
public final class CallTimer {

    // In ticks
    static final int ANY_BIRD = 10 * 20;
    static final int SAME_BIRD = 30 * 20;
    /** Once it may, a bird calls on average after this time. */
    static final int PATIENCE = 40 * 20;
    static final int GEESE = 5 * 20;

    private final Random random;
    private int silence = ANY_BIRD;
    private int gooseSilence;

    public CallTimer(Random random) {
        this.random = random;
    }

    /** Once per tick. */
    public void tick() {
        silence--;
        gooseSilence--;
    }

    /**
     * Asked once per tick for every bird that is awake and close enough.
     *
     * @param sinceItsLast how long ago it called, in ticks, negative if it never did
     */
    public boolean lets(float sinceItsLast) {
        boolean hasRested = sinceItsLast < 0 || sinceItsLast >= SAME_BIRD;
        if (silence > 0 || !hasRested || random.nextInt(PATIENCE) != 0) return false;
        silence = ANY_BIRD;
        return true;
    }

    /** Asked once per tick for every flock of geese. */
    public boolean letsGeese() {
        if (gooseSilence > 0) return false;
        gooseSilence = GEESE + random.nextInt(GEESE / 2);
        return true;
    }
}
