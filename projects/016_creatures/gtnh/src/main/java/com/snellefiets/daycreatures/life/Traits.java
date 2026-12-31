package com.snellefiets.daycreatures.life;

import java.util.Random;

import com.snellefiets.daycreatures.mind.Temperament;

/** What an animal is born with, and what its young have from it. */
public final class Traits {

    /** How many of a hundred have the coat of their parent. */
    private static final int SAME_COAT = 80;
    private static final float CHANGE = 0.15F;

    public final byte coat;
    public final Temperament temperament;

    public Traits(byte coat, Temperament temperament) {
        this.coat = coat;
        this.temperament = temperament;
    }

    public static Traits roll(Species species, Random random) {
        return new Traits(species.rollCoat(random), Temperament.roll(random));
    }

    /** Those of a child. */
    public Traits passOn(Species species, Random random) {
        boolean isInherited = species != Species.DEER && random.nextInt(100) < SAME_COAT;
        return new Traits(
            isInherited ? coat : species.rollCoat(random),
            new Temperament(near(temperament.boldness, random), near(temperament.curiousness, random)));
    }

    private static float near(float parent, Random random) {
        return parent + (random.nextFloat() * 2 - 1) * CHANGE;
    }
}
