package com.snellefiets.daycreatures.animal;

/** The size a player sees. It never jumps from one stage of growth to the next. */
public final class Growing {

    /** In one tick. */
    private static final float STEP = 0.005F;
    private static final float UNKNOWN = 0;

    private float size = UNKNOWN;
    private float before = UNKNOWN;

    /** Call once per tick. */
    public void tick(float goal) {
        before = size;
        size = size == UNKNOWN ? goal : Math.min(goal, size + STEP);
        if (before == UNKNOWN) before = size;
    }

    /** @param goal counts as long as nobody has called {@link #tick} */
    public float at(float partialTicks, float goal) {
        return size == UNKNOWN ? goal : before + (size - before) * partialTicks;
    }
}
