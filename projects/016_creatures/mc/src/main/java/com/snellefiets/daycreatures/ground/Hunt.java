package com.snellefiets.daycreatures.ground;

import net.minecraft.world.entity.Entity;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.life.Carrion;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.LifeTask;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.place.EntityRemains;
import com.snellefiets.daycreatures.place.Shelter;
import com.snellefiets.daycreatures.place.Wildlife;

/** Whom a fox is after, and when it is time for the next one. There are no dice: it gets whom it touches. */
final class Hunt {

    // In blocks
    private static final double SEES = 28;
    private static final double LOSES = 36;
    /** Whoever is higher up than this is on a tree. */
    private static final double OUT_OF_REACH = 2;
    /** From one side to the other. */
    private static final double SNAPS = 0.35;

    // In ticks
    private static final int AFTER_A_MEAL = 5 * 60 * 20;
    private static final int AFTER_A_MISS = 60 * 20;
    /** So long it remembers how a hedgehog feels. */
    private static final int AFTER_A_HEDGEHOG = 20 * 60 * 20;

    private final EntityFox fox;
    private EntitySmallAnimal prey;
    private int restUntil;
    private int forgetsSpines;

    Hunt(EntityFox fox) {
        this.fox = fox;
    }

    /** @return is it hungry, and is there somebody to hunt? */
    boolean begins() {
        boolean isHungry = !LifeTask.goesOn(fox.level()) || fox.life()
            .vitals().fed < Weights.SATED;
        if (!isHungry || fox.tickCount < restUntil) return false;
        prey = null;
        for (Species species : Species.values()) {
            boolean isPrey = fox.species()
                .gain(species) > 0;
            if (isPrey) lookFor(species);
        }
        if (prey == null && fox.tickCount >= forgetsSpines) lookFor(Species.HEDGEHOG);
        return prey != null;
    }

    /** One of these is its prey from now on if none it has seen before is closer. */
    private void lookFor(Species species) {
        double shortest = prey == null ? SEES : distance();
        for (Member member : Wildlife.of(fox.level())
            .members(species)) {
            double distance = Math.hypot(member.x - fox.getX(), member.z - fox.getZ());
            if (member.named || distance >= shortest) continue;
            Entity one = fox.level()
                .getEntity(member.number);
            if (!(one instanceof EntitySmallAnimal) || !isInTheOpen((EntitySmallAnimal) one)) continue;
            shortest = distance;
            prey = (EntitySmallAnimal) one;
        }
    }

    private boolean isInTheOpen(EntitySmallAnimal one) {
        if (!one.isAlive() || !one.onGround() || isOutOfReach(one)) return false;
        return !Shelter.covered(
            Wildlife.of(fox.level()).look,
            (int) Math.floor(one.getX()),
            (int) Math.floor(one.getY() + 0.1),
            (int) Math.floor(one.getZ()));
    }

    private boolean isOutOfReach(EntitySmallAnimal one) {
        return Math.abs(one.getY() - fox.getY()) > OUT_OF_REACH;
    }

    EntitySmallAnimal prey() {
        return prey;
    }

    Species quarry() {
        return ((Inhabitant) prey).species();
    }

    /** x and z of its prey, {@code null} once it has got away. */
    double[] target() {
        return isLost() ? null : new double[] { prey.getX(), prey.getZ() };
    }

    boolean isLost() {
        return !prey.isAlive() || distance() > LOSES || isOutOfReach(prey);
    }

    double distance() {
        return Math.hypot(prey.getX() - fox.getX(), prey.getZ() - fox.getZ());
    }

    /** Is its prey running away? */
    boolean isNoticed() {
        double pace = Math.hypot(prey.getX() - prey.xo, prey.getZ() - prey.zo);
        return pace > Weights.RUNNING_PACE;
    }

    /** Takes its prey if it is close enough. */
    boolean snap() {
        if (isLost() || distance() > SNAPS + (fox.getBbWidth() + prey.getBbWidth()) / 2) return false;
        Species species = quarry();
        fox.life()
            .vitals()
            .feed(
                fox.species()
                    .gain(species));
        fox.carry(species);
        prey.discard();
        return true;
    }

    void missed() {
        restUntil = fox.tickCount + AFTER_A_MISS
            + fox.dice()
                .nextInt(AFTER_A_MISS);
    }

    /** Nothing but spines. */
    void gaveUp() {
        missed();
        forgetsSpines = fox.tickCount + AFTER_A_HEDGEHOG;
    }

    boolean isCarrying() {
        return fox.carried() != null;
    }

    void finished() {
        Species eaten = fox.carried();
        if (eaten != null) EntityRemains.leave(fox, eaten, Carrion.LEFTOVERS);
        fox.carry(null);
        restUntil = fox.tickCount + AFTER_A_MEAL;
    }
}
