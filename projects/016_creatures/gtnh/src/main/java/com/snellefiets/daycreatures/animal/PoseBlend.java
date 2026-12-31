package com.snellefiets.daycreatures.animal;

/** Fades from one pose to the next. */
public final class PoseBlend<P> {

    private static final int TICKS = 4;

    private P pose;
    private P before;
    private int ticks = TICKS;

    public PoseBlend(P first) {
        pose = before = first;
    }

    /** Call once per tick. */
    public void tick(P now) {
        if (now != pose) {
            before = pose;
            pose = now;
            ticks = 0;
        } else if (ticks < TICKS) {
            ticks++;
        }
    }

    public P pose() {
        return pose;
    }

    public P before() {
        return before;
    }

    /** From 0, still the pose before, to 1, all of the new one. */
    public float part(float partialTicks) {
        return Math.min(1, (ticks + partialTicks) / TICKS);
    }
}
