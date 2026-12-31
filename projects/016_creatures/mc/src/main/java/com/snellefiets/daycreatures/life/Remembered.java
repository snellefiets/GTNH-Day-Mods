package com.snellefiets.daycreatures.life;

import java.util.Random;
import java.util.UUID;

import net.minecraft.nbt.CompoundTag;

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
    /** Level time when somebody was near it. */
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

    CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putString(KIND, species.name);
        tag.putLong(ID_MOST, id.getMostSignificantBits());
        tag.putLong(ID_LEAST, id.getLeastSignificantBits());
        tag.putDouble(X, x);
        tag.putDouble(Z, z);
        tag.putByte(COAT, traits.coat);
        tag.putFloat(BOLDNESS, traits.temperament.boldness);
        tag.putFloat(CURIOUSNESS, traits.temperament.curiousness);
        tag.putLong(SEEN, seen);
        vitals.write(tag);
        return tag;
    }

    static Remembered read(CompoundTag tag) {
        Species species = Species.of(tag.getStringOr(KIND, ""));
        Temperament temperament = new Temperament(tag.getFloatOr(BOLDNESS, 0), tag.getFloatOr(CURIOUSNESS, 0));
        return new Remembered(
            new UUID(tag.getLongOr(ID_MOST, 0), tag.getLongOr(ID_LEAST, 0)),
            species,
            new Traits(tag.getByteOr(COAT, (byte) 0), temperament),
            Vitals.read(tag, species, 0, new Random()))
            .at(tag.getDoubleOr(X, 0), tag.getDoubleOr(Z, 0), tag.getLongOr(SEEN, 0));
    }
}
