package com.snellefiets.daycreatures.squirrel;

/** Something that happens again and again with a pause in between. */
final class Beat {

    private static final long NEVER = -1;

    /** In ticks. */
    int pause;
    private long last = NEVER;

    Beat(int pause) {
        this.pause = pause;
    }

    boolean isDue(long now) {
        return last == NEVER || now - last >= pause;
    }

    /** @return ticks since the last time, 0 at the beginning */
    int next(long now) {
        int elapsed = last == NEVER ? 0 : (int) (now - last);
        last = now;
        return elapsed;
    }
}
