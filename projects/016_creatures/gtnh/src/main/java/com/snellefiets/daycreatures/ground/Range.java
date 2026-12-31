package com.snellefiets.daycreatures.ground;

import net.minecraft.nbt.NBTTagCompound;

import com.snellefiets.daycreatures.mind.Journey;
import com.snellefiets.daycreatures.mind.Journey.Purpose;

/** Where an animal of the ground lives, and its way there if it is somewhere else. */
public final class Range {

    private static final String HOME_X = "HomeX";
    private static final String HOME_Z = "HomeZ";
    /** So far outside its home it turns back, in blocks. */
    private static final double OUTSIDE = 6;
    /** Further away than on any journey, in blocks: somebody carried it here. */
    private static final double CARRIED = 256;
    /** After so many ways that led nowhere it stays where it is. */
    private static final int TRIES = 4;

    private final EntityGroundAnimal animal;
    /** As x and z, {@code null} until it has one. */
    private double[] home;
    private Journey journey;
    private int failures;

    Range(EntityGroundAnimal animal) {
        this.animal = animal;
    }

    /** The middle of it as x and z. If it does not have one yet, it is right here. */
    public double[] home() {
        if (home == null) home = here();
        return home;
    }

    void setHome(double[] home) {
        this.home = home;
    }

    private double[] here() {
        return new double[] { animal.posX, animal.posZ };
    }

    private double reach() {
        return animal.manners.species.habits.home;
    }

    boolean contains(double x, double z) {
        return Math.hypot(x - home()[0], z - home()[1]) <= reach();
    }

    /** For good. */
    void moveTo(double[] goal) {
        home = goal;
        setOut(Purpose.MOVE);
    }

    private void setOut(Purpose purpose) {
        journey = new Journey(purpose, here(), home);
        failures = 0;
    }

    /** Where it is going, {@code null} if it is at home. */
    Journey journey() {
        double distance = Math.hypot(animal.posX - home()[0], animal.posZ - home()[1]);
        if (distance <= reach()) {
            journey = null;
        } else if (distance > CARRIED) {
            settleHere();
        } else if (journey == null && distance > reach() + OUTSIDE) {
            setOut(Purpose.RETURN);
        }
        return journey;
    }

    void gotStuck() {
        if (++failures >= TRIES) settleHere();
    }

    private void settleHere() {
        home = here();
        journey = null;
        animal.life()
            .vitals().arrived = animal.worldObj.getTotalWorldTime();
    }

    void write(NBTTagCompound tag) {
        // It may be saved before it was put anywhere
        if (home == null) return;
        tag.setDouble(HOME_X, home[0]);
        tag.setDouble(HOME_Z, home[1]);
    }

    void read(NBTTagCompound tag) {
        if (tag.hasKey(HOME_X)) home = new double[] { tag.getDouble(HOME_X), tag.getDouble(HOME_Z) };
    }

    @Override
    public String toString() {
        return String.format("home %.0f %.0f", home()[0], home()[1]) + (journey == null ? "" : " under way");
    }
}
