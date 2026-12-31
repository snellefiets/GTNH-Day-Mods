package com.snellefiets.daycreatures.life;

import java.util.EnumMap;
import java.util.Map;

import com.snellefiets.daycreatures.mind.Weights;

/** An area somebody has been to: a wood, a meadow or both. Animals live here, or new ones will come one day. */
public final class Habitat {

    /** It reaches this far around its middle, in blocks. */
    public static final double REACH = 32;
    /** Nobody has counted the grass or looked for water yet. */
    public static final float UNKNOWN = -1;
    /** This many trees bear as many nuts as there can be. */
    private static final float FULL_OF_TREES = 12;
    /** With this much of it under water there is as much fish as there can be. */
    private static final float FULL_OF_WATER = 0.25F;

    public final int x;
    public final int z;
    /** Trees close to its middle. */
    public int trees;
    /** How much of it is covered with grass, 0 to 1. */
    public float grass = UNKNOWN;
    /** How much of it is deep water, 0 to 1. */
    public float water = UNKNOWN;
    public long seen;
    /** The last round its food has grown in. */
    public int round;

    /** From 0, eaten up, to 1, untouched. */
    private final float[] food = new float[Food.values().length];
    /** When somebody came here for the first time and looked for animals of this species. */
    private final Map<Species, Long> found = new EnumMap<>(Species.class);
    /** The first one of its area, the only one that may have been inhabited before anybody came. */
    public boolean first;

    public Habitat(int x, int z, int trees, long seen) {
        this.x = x;
        this.z = z;
        this.trees = trees;
        this.seen = seen;
        for (Food kind : Food.values()) setLevel(kind, kind.atFirst());
    }

    double distanceSquared(double fromX, double fromZ) {
        return (x - fromX) * (x - fromX) + (z - fromZ) * (z - fromZ);
    }

    /** Could an animal of this species live here? */
    boolean suits(Species species) {
        Habits habits = species.habits;
        if (habits.water > 0) return water >= habits.water && (grass >= habits.grass || trees >= habits.trees);
        boolean enoughGrass = habits.grass == 0 || grass >= habits.grass;
        return enoughGrass && trees >= habits.trees;
    }

    /** Does it know for sure that this is no place for it? */
    boolean isBare(Species species) {
        boolean isKnown = grass != UNKNOWN && (species.habits.water == 0 || water != UNKNOWN);
        return isKnown && !suits(species);
    }

    float level(Food kind) {
        return food[kind.ordinal()];
    }

    public void setLevel(Food kind, float level) {
        food[kind.ordinal()] = level;
    }

    /** How much there is if nobody has eaten anything, 0 to 1. */
    float capacity(Food kind) {
        float wood = Math.min(1, trees / FULL_OF_TREES);
        switch (kind) {
            case NUTS:
            case LEAVES:
                return wood;
            case BEETLES:
                return Math.max(wood, grass);
            case FISH:
                return Math.max(0, Math.min(1, water / FULL_OF_WATER));
            case CARRION:
                return 1;
            default:
                return Math.max(0, grass);
        }
    }

    float supply(Food kind) {
        return level(kind) * capacity(kind);
    }

    /** Is there hardly anything left of it? */
    public boolean isShortOf(Food kind) {
        return level(kind) < Weights.EATEN_UP;
    }

    Long found(Species species) {
        return found.get(species);
    }

    void setFound(Species species, long time) {
        found.put(species, time);
    }
}
