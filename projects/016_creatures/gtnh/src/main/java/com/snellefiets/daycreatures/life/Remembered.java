package com.snellefiets.daycreatures.life;

import java.util.Random;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;

import com.snellefiets.daycreatures.mind.Temperament;

/** An animal nobody is near. It is not in the world, but its life goes on. */
public final class Remembered {

    // Names in the saved world, they must never change
    private static final String KIND = "Kind";
    private static final String ID_MOST = "UUIDMost";
    private static final String ID_LEAST = "UUIDLeast";
    private static final String X = "X";
    private static final String Z = "Z";
    private static final String COAT = "Fur";
    private static final String BOLDNESS = "Boldness";
    private static final String CURIOUSNESS = "Curiousness";
    private static final String SEEN = "Seen";

    public final UUID id;
    public final Species species;
    public final Traits traits;
    public final Vitals vitals;
    /** The middle of its home. Only the {@link Ledger} may change it. */
    double x;
    double z;
    /** World time when somebody was near it. */
    public long seen;

    public Remembered(UUID id, Species species, Traits traits, Vitals vitals) {
        this.id = id;
        this.species = species;
        this.traits = traits;
        this.vitals = vitals;
    }

    public Remembered at(double x, double z, long seen) {
        this.x = x;
        this.z = z;
        this.seen = seen;
        return this;
    }

    public double x() {
        return x;
    }

    public double z() {
        return z;
    }

    Individual asIndividual() {
        // One with a name never leaves the world
        boolean named = false;
        return new Individual(species, vitals, new double[] { x, z }, named);
    }

    NBTTagCompound write() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString(KIND, species.name);
        tag.setLong(ID_MOST, id.getMostSignificantBits());
        tag.setLong(ID_LEAST, id.getLeastSignificantBits());
        tag.setDouble(X, x);
        tag.setDouble(Z, z);
        tag.setByte(COAT, traits.coat);
        tag.setFloat(BOLDNESS, traits.temperament.boldness);
        tag.setFloat(CURIOUSNESS, traits.temperament.curiousness);
        tag.setLong(SEEN, seen);
        vitals.write(tag);
        return tag;
    }

    static Remembered read(NBTTagCompound tag) {
        Species species = Species.of(tag.getString(KIND));
        Temperament temperament = new Temperament(tag.getFloat(BOLDNESS), tag.getFloat(CURIOUSNESS));
        return new Remembered(
            new UUID(tag.getLong(ID_MOST), tag.getLong(ID_LEAST)),
            species,
            new Traits(tag.getByte(COAT), temperament),
            Vitals.read(tag, species, 0, new Random())).at(tag.getDouble(X), tag.getDouble(Z), tag.getLong(SEEN));
    }
}
