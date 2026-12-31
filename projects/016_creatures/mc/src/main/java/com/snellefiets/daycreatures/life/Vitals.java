package com.snellefiets.daycreatures.life;

import java.util.Random;
import java.util.UUID;

import net.minecraft.nbt.CompoundTag;

import com.snellefiets.daycreatures.mind.Weights;

/** The course of one life, in rounds. One round is the time from one Tick Day to the next. */
public final class Vitals {

    // Names in the saved world, they must never change
    private static final String AGE = "Age";
    private static final String LIFESPAN = "Lifespan";
    private static final String FED = "Fed";
    private static final String STAYS = "Stays";
    private static final String CROWDED = "Crowded";
    private static final String ARRIVED = "Arrived";
    private static final String TREES = "TreesAround";
    private static final String ROUND = "Round";
    private static final String DUE = "Due";
    private static final String DUE_DAY = "DueDay";
    private static final String LITTER = "Litter";
    private static final String PARENT = "Parent";

    /** Until an animal has seen a round, for example right after it came out of a spawn egg. */
    public static final int NEVER = -1;
    /** Neither hungry nor full, for those from a time without hunger too. */
    private static final float CONTENT = 0.7F;

    public int age;
    public int lifespan;
    /** From 0, starved, to 1, full. */
    public float fed = CONTENT;
    /** Rounds until it wants to live somewhere else. */
    public int stays;
    /** Rounds in a row without a place of its own. */
    public int crowded;
    /** Level time when it came to where it lives now. Whoever came last has to go first. */
    public long arrived;
    /** Trees around it when somebody last counted them. */
    public int trees;
    /** The last round it took part in. */
    public int round = NEVER;
    /** The last round it had company in. Forgotten when the world is closed. */
    int met = NEVER;
    /** Who it follows on its first day. */
    public UUID parent;

    /** What was decided but has not happened yet: {@code YOUNG}, {@code DIE} or {@code STAY} for nothing. */
    public Decision due = Decision.STAY;
    /** The day in the world when it was decided. */
    public long dueDay;
    /** And the round. Forgotten when the world is closed. */
    int dueRound = NEVER;
    /** How many young are due. */
    public int litter = 1;

    private Vitals(int age, int lifespan, long arrived) {
        this.age = age;
        this.lifespan = lifespan;
        this.arrived = arrived;
        // Enough until somebody counts them
        trees = Weights.TREES_FOR_ONE;
    }

    /** From now on it lives somewhere else. */
    public void moves(Random random) {
        stays = Weights.SHORTEST_STAY + random.nextInt(Weights.LONGEST_STAY - Weights.SHORTEST_STAY + 1);
        crowded = 0;
    }

    /** It has eaten. */
    public void feed(float amount) {
        fed = Math.min(1, fed + amount);
    }

    /** Somebody new, just grown up. */
    public static Vitals settler(Species species, long now, Random random) {
        Vitals settler = new Vitals(Weights.ADULT, species.habits.lifespan(random), now);
        settler.moves(random);
        return settler;
    }

    public static Vitals newborn(Species species, long now, Random random) {
        Vitals newborn = new Vitals(0, species.habits.lifespan(random), now);
        newborn.moves(random);
        return newborn;
    }

    /** The beginning of a life right beside this one. */
    public Vitals child(UUID parent, Species species, long now, Random random) {
        Vitals child = newborn(species, now, random);
        child.trees = trees;
        child.round = round;
        child.parent = parent;
        return child;
    }

    /** Lets rounds pass. An animal with a name grows up, but never gets old. */
    public void pass(int rounds, boolean named) {
        age = named ? Math.max(age, Math.min(Weights.ADULT, age + rounds)) : age + rounds;
    }

    /** What it decided in this round and what happens later, when nobody is looking. */
    void expect(Individual decided, long today) {
        boolean leaves = decided.decision == Decision.MOVE_ON || decided.decision == Decision.SEEK;
        // A guest from next door may have been faster than its own turn
        boolean isExpecting = decided.decision == Decision.STAY && decided.unborn() > 0;
        if (due == Decision.DIE || isExpecting) return;
        due = leaves ? Decision.STAY : decided.decision;
        dueRound = decided.round;
        dueDay = today;
        litter = decided.litter;
    }

    /** Somebody has given it a name. From now on it does not die by itself, no matter what was decided before. */
    void spare() {
        if (due == Decision.DIE) due = Decision.STAY;
    }

    public boolean isNewborn() {
        return age == 0;
    }

    boolean isAdult() {
        return age >= Weights.ADULT;
    }

    /** 0, 1, and 2 for an adult. */
    public int growth() {
        return Math.min(Weights.ADULT, age);
    }

    public void write(CompoundTag tag) {
        tag.putInt(AGE, age);
        tag.putInt(LIFESPAN, lifespan);
        tag.putFloat(FED, fed);
        tag.putInt(STAYS, stays);
        tag.putInt(CROWDED, crowded);
        tag.putLong(ARRIVED, arrived);
        tag.putInt(TREES, trees);
        tag.putInt(ROUND, round);
        tag.putByte(DUE, (byte) due.ordinal());
        tag.putLong(DUE_DAY, dueDay);
        if (litter > 1) tag.putByte(LITTER, (byte) litter);
        if (parent != null) tag.putString(PARENT, parent.toString());
    }

    /** Animals from version 0.1.0 have no age yet. They get one, so that not all of them die on the same day. */
    public static Vitals read(CompoundTag tag, Species species, long now, Random random) {
        if (!tag.contains(LIFESPAN)) {
            Vitals vitals = settler(species, now, random);
            vitals.age += random.nextInt(vitals.lifespan - Weights.ADULT);
            return vitals;
        }
        Vitals vitals = new Vitals(tag.getIntOr(AGE, 0), tag.getIntOr(LIFESPAN, 0), tag.getLongOr(ARRIVED, 0));
        vitals.moves(random);
        if (tag.contains(FED)) vitals.fed = tag.getFloatOr(FED, 0);
        if (tag.contains(STAYS)) vitals.stays = tag.getIntOr(STAYS, 0);
        vitals.crowded = tag.getIntOr(CROWDED, 0);
        vitals.trees = tag.getIntOr(TREES, 0);
        vitals.round = tag.getIntOr(ROUND, 0);
        vitals.readDue(tag);
        if (tag.contains(PARENT)) vitals.parent = parse(tag.getStringOr(PARENT, ""));
        return vitals;
    }

    private void readDue(CompoundTag tag) {
        int number = tag.getByteOr(DUE, (byte) 0);
        due = number >= 0 && number < Decision.values().length ? Decision.values()[number] : Decision.STAY;
        dueDay = tag.getLongOr(DUE_DAY, 0);
        litter = Math.max(1, tag.getByteOr(LITTER, (byte) 0));
    }

    private static UUID parse(String id) {
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException broken) {
            return null;
        }
    }
}
