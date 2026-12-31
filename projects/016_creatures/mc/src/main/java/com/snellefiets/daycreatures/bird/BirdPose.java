package com.snellefiets.daycreatures.bird;

/** What a bird looks like it is doing. */
public enum BirdPose {

    SIT,
    PREEN,
    SLEEP,
    /** Hops or walks about and pecks. */
    GROUND,
    FLY,
    /** Bent down to what it holds in its claws. */
    EAT;

    private static final BirdPose[] ALL = values();

    static BirdPose of(int number) {
        return number >= 0 && number < ALL.length ? ALL[number] : SIT;
    }
}
