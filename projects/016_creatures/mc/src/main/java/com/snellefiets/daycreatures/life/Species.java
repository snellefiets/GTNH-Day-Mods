package com.snellefiets.daycreatures.life;

import java.util.Random;

import com.snellefiets.daycreatures.mind.Weights;

/** The animals that live by the rules of this package. A new one only needs a line here. */
public enum Species {

    SQUIRREL("squirrel", Realm.TREES, new Habits(Food.NUTS, 0.09F).home(Weights.HOME, Weights.SPACING, 0)
        .moves(Weights.SPACING, Weights.FAR_WAY)
        .lives(12, 24)
        .visits(192)
        .needs(Weights.TREES_FOR_ONE, 0)
        .leaves(0.3F)
        .seen(24, 96, 128), 60, 25, 15),

    HARE("hare", Realm.GROUND, new Habits(Food.GRASS, 0.11F).home(20, 16, 16)
        .moves(32, 128)
        .lives(12, 22)
        .young(128, 0.4F, 1, 3)
        .needs(0, 0.25F)
        .settles(2, 0.35F)
        .leaves(0.5F)
        .seen(36, 96, 128), 60, 25, 15),

    MOUSE("mouse", Realm.GROUND, new Habits(Food.SEEDS, 0.06F).home(8, 0, 20)
        .moves(24, 80)
        .lives(6, 12)
        .young(64, 0.45F, 2, 4)
        .needs(0, 0.1F)
        .settles(3, 0.35F)
        .seen(16, 40, 56), 50, 30, 20),

    HEDGEHOG("hedgehog", Realm.GROUND, new Habits(Food.BEETLES, 0.05F).home(24, 48, 20)
        .moves(48, 160)
        .lives(15, 28)
        .young(160, 0.2F, 1, 2)
        .needs(1, 0.1F)
        .settles(1, 0.35F)
        .newcomers(1 / 20F, 1)
        .leaves(0.2F)
        .seen(24, 64, 128), 70, 30),

    /** Its coat shows whether it is a doe or a buck. */
    DEER("deer", Realm.GROUND, new Habits(Food.LEAVES, 0.07F).home(40, 0, 12)
        .moves(48, 256)
        .lives(30, 50)
        .young(96, 0.15F, 1, 1)
        .needs(4, 0.15F)
        .settles(2, 0.25F)
        .newcomers(1 / 40F, 2)
        .herds()
        .leaves(0.9F)
        .seen(56, 96, 128), 60, 40),
    /** It eats fish, but only as a number. The one it holds is drawn. */
    OTTER("otter", Realm.GROUND, new Habits(Food.FISH, 0.08F).home(40, 128, 0)
        .moves(48, 256)
        .lives(20, 35)
        .young(256, 0.12F, 1, 2)
        .needs(1, 0.1F)
        .needsWater(0.05F)
        .settles(1, 0.3F)
        .newcomers(1 / 40F, 1)
        .leaves(0.4F)
        .seen(36, 96, 128), 75, 25),
    /** After those it hunts, so that they have already decided when it is its turn. */
    FOX("fox", Realm.GROUND, new Habits(Food.BEETLES, 0.06F).home(40, 192, 16)
        .hunts(0.1F, new Prey(MOUSE, 0.3F, 0.25F), new Prey(HARE, 0.25F, 0.6F), new Prey(SQUIRREL, 0.05F, 0.35F))
        .frightens(HEDGEHOG, DEER, OTTER)
        .moves(64, 256)
        .lives(25, 45)
        .young(384, 0.08F, 1, 2)
        .needs(3, 0.1F)
        .settles(1, 0.3F)
        .newcomers(1 / 40F, 1)
        .leaves(0.7F)
        .seen(48, 96, 128), 70, 22, 8),
    OWL("owl", Realm.AIR, new Habits(Food.BEETLES, 0.05F).home(48, 160, 16)
        .hunts(0.12F, new Prey(MOUSE, 0.35F, 0.3F))
        .moves(64, 256)
        .lives(25, 45)
        .young(320, 0.08F, 1, 2)
        .needs(3, 0.1F)
        .settles(1, 0.3F)
        .newcomers(1 / 40F, 1)
        .seen(48, 96, 128), 100),
    /** The last one, so that it finds what the others leave in the same round. It comes flying from far away. */
    CROW("crow", Realm.AIR, new Habits(Food.BEETLES, 0.05F).home(160, 0, 20)
        .scavenges(0.2F, 1.2F)
        .moves(64, 160)
        .lives(20, 40)
        .young(256, 0.3F, 1, 2)
        .needs(1, 0)
        .settles(2, 0.35F)
        .newcomers(1 / 40F, 1)
        .seen(128, 0, 192), 100);

    /** Where it feels at home. */
    public enum Realm {
        TREES,
        /** The otter as well, although it rather swims. */
        GROUND,
        AIR
    }

    private static final Species[] ALL = values();

    /** Stored in saved worlds. */
    public final String name;
    public final Realm realm;
    public final Habits habits;
    /** How many of a hundred have which coat. */
    private final int[] coats;

    Species(String name, Realm realm, Habits habits, int... coats) {
        this.name = name;
        this.realm = realm;
        this.habits = habits;
        this.coats = coats;
    }

    /** Before version 0.5.0 there were only squirrels, and nothing was stored about it. */
    public static Species of(String name) {
        for (Species species : ALL) if (species.name.equals(name)) return species;
        return SQUIRREL;
    }

    /** From one home to the next, in blocks. */
    public double spacing() {
        return habits.spacing;
    }

    public boolean isHunter() {
        return !habits.prey.isEmpty();
    }

    /** @return how much one of these feeds it, 0 if it does not hunt them */
    public float gain(Species prey) {
        Prey kind = habits.prey(prey);
        return kind == null ? 0 : kind.fills;
    }

    /** Whoever is hunted by it, and some others as well. */
    public boolean frightens(Species other) {
        return gain(other) > 0 || habits.frightens.contains(other);
    }

    /** @return the number of a coat */
    public byte rollCoat(Random random) {
        int left = random.nextInt(100);
        for (int coat = 0; coat < coats.length; coat++) {
            left -= coats[coat];
            if (left < 0) return (byte) coat;
        }
        return 0;
    }
}
