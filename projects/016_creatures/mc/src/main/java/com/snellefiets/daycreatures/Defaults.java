package com.snellefiets.daycreatures;

import com.snellefiets.daycreatures.life.Species;

/** What one could set in Day Creatures. Here nobody has to, these are its default values. */
public final class Defaults {

    // Squirrels
    /** So many of them stay close together, further apart than {@link #DISTANCE} they do not count. */
    public static final int MOST_TOGETHER = 2;
    /** In blocks. */
    public static final int DISTANCE = 8;
    /** How likely they have young after a visit, in percent. */
    public static final int CHANCE_OF_YOUNG = 35;

    // Birds
    /** So many of one kind are around one player at most, not counting owls. */
    public static final int BIRDS_AROUND = 3;
    public static final int SMALL_BIRDS_TOGETHER = 2;
    public static final int CROWS_TOGETHER = 3;
    /** In blocks. */
    public static final int BIRD_DISTANCE = 8;

    /** Whoever spends this much time somewhere is at home there. */
    public static final int HOME_MINUTES = 30;
    /** From one flock of wild geese to the next. */
    public static final int DAYS_BETWEEN_FLOCKS = 3;

    private Defaults() {}

    /** So many of this species live around one player at most. */
    public static int mostAround(Species species) {
        return switch (species) {
            case SQUIRREL -> 5;
            case HARE -> 8;
            case MOUSE -> 16;
            case HEDGEHOG, FOX, OWL, OTTER -> 2;
            case DEER -> 4;
            case CROW -> 3;
        };
    }
}
