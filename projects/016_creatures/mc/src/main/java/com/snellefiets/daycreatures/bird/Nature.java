package com.snellefiets.daycreatures.bird;

import java.util.Random;

import net.minecraft.nbt.CompoundTag;

import com.snellefiets.daycreatures.mind.Temperament;

/** What a bird keeps for its whole life, and the only thing about it that is saved. */
final class Nature {

    // Stored in every saved world
    private static final String BOLDNESS = "Boldness";
    private static final String CURIOUSNESS = "Curiousness";
    private static final String HOME_X = "HomeX";
    private static final String HOME_Z = "HomeZ";

    private Temperament temperament;
    private double[] home;

    Nature(Random random) {
        temperament = Temperament.roll(random);
    }

    Temperament temperament() {
        return temperament;
    }

    void setTemperament(Temperament temperament) {
        this.temperament = temperament;
    }

    /** x and z of the place where it got its name, {@code null} for a wild bird. */
    double[] home() {
        return home;
    }

    void settle(double x, double z) {
        home = new double[] { x, z };
    }

    void write(CompoundTag tag) {
        tag.putFloat(BOLDNESS, temperament.boldness);
        tag.putFloat(CURIOUSNESS, temperament.curiousness);
        if (home == null) return;
        tag.putDouble(HOME_X, home[0]);
        tag.putDouble(HOME_Z, home[1]);
    }

    void read(CompoundTag tag) {
        if (tag.contains(BOLDNESS)) {
            temperament = new Temperament(tag.getFloatOr(BOLDNESS, 0), tag.getFloatOr(CURIOUSNESS, 0));
        }
        if (tag.contains(HOME_X)) settle(tag.getDoubleOr(HOME_X, 0), tag.getDoubleOr(HOME_Z, 0));
    }
}
