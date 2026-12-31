package com.snellefiets.daycreatures.bird;

import java.util.Random;

import net.minecraft.nbt.NBTTagCompound;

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

    void write(NBTTagCompound tag) {
        tag.setFloat(BOLDNESS, temperament.boldness);
        tag.setFloat(CURIOUSNESS, temperament.curiousness);
        if (home == null) return;
        tag.setDouble(HOME_X, home[0]);
        tag.setDouble(HOME_Z, home[1]);
    }

    void read(NBTTagCompound tag) {
        if (tag.hasKey(BOLDNESS)) temperament = new Temperament(tag.getFloat(BOLDNESS), tag.getFloat(CURIOUSNESS));
        if (tag.hasKey(HOME_X)) settle(tag.getDouble(HOME_X), tag.getDouble(HOME_Z));
    }
}
