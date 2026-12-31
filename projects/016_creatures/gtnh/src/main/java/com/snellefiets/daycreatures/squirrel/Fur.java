package com.snellefiets.daycreatures.squirrel;

import java.util.Random;

/** The three colours. The order is stored in saved worlds. */
public enum Fur {

    RED("red", 60),
    GRAY("gray", 25),
    DARK("dark", 15);

    private static final Fur[] ALL = values();

    /** Ends the name of the texture. */
    public final String name;
    private final int percent;

    Fur(String name, int percent) {
        this.name = name;
        this.percent = percent;
    }

    public static Fur of(int number) {
        return ALL[number >= 0 && number < ALL.length ? number : 0];
    }

    public static Fur roll(Random random) {
        int left = random.nextInt(100);
        for (Fur fur : ALL) {
            left -= fur.percent;
            if (left < 0) return fur;
        }
        return RED;
    }
}
