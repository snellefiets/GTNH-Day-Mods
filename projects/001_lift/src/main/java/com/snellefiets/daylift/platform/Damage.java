package com.snellefiets.daylift.platform;

/** The same calculation as for the minecart: a hit counts tenfold, 1 goes away per tick, above 40 it breaks. */
final class Damage {

    private static final float PER_HIT_POINT = 10.0F;
    private static final float BREAKS_AT = 40.0F;

    private float amount;

    void add(float hitPoints) {
        amount += hitPoints * PER_HIT_POINT;
    }

    /** Once per tick. */
    void recover() {
        if (amount > 0) amount--;
    }

    boolean isBroken() {
        return amount > BREAKS_AT;
    }
}
