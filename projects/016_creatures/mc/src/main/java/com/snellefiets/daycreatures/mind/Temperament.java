package com.snellefiets.daycreatures.mind;

import java.util.Random;

/** What makes one animal different from the next. Both values go from 0.2 to 1 and stay for its whole life. */
public final class Temperament {

    private static final float LOWEST = 0.2F;

    public final float boldness;
    public final float curiousness;

    public Temperament(float boldness, float curiousness) {
        this.boldness = clamp(boldness);
        this.curiousness = clamp(curiousness);
    }

    public static Temperament roll(Random random) {
        return new Temperament(LOWEST + (1 - LOWEST) * random.nextFloat(), LOWEST + (1 - LOWEST) * random.nextFloat());
    }

    private static float clamp(float value) {
        return Math.max(LOWEST, Math.min(1, value));
    }
}
