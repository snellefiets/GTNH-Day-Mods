package com.snellefiets.daycreatures.ground;

import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.life.Carrion;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.LifeTask;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.order.Reports;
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
        boolean isHungry = !LifeTask.goesOn(fox.worldObj) || fox.life()
            .vitals().fed < Weights.SATED;
        if (!isHungry || fox.ticksExisted < restUntil) return false;
        prey = null;
        for (Species species : Species.values()) {
            boolean isPrey = fox.species()
                .gain(species) > 0;
            if (isPrey) lookFor(species);
        }
        if (prey == null && fox.ticksExisted >= forgetsSpines) lookFor(Species.HEDGEHOG);
        return prey != null;
    }

    /** One of these is its prey from now on if none it has seen before is closer. */
    private void lookFor(Species species) {
        double shortest = prey == null ? SEES : distance();
        for (Member member : Wildlife.of(fox.worldObj)
            .members(species)) {
            double distance = Math.hypot(member.x - fox.posX, member.z - fox.posZ);
            if (member.named || distance >= shortest) continue;
            Entity one = fox.worldObj.getEntityByID(member.number);
            if (!(one instanceof EntitySmallAnimal) || !isInTheOpen((EntitySmallAnimal) one)) continue;
            shortest = distance;
            prey = (EntitySmallAnimal) one;
        }
    }

    /** This one, hungry or not. @return is it within reach? If not, nothing has changed */
    boolean takeOn(Entity one) {
        if (!(one instanceof EntitySmallAnimal other) || !isInTheOpen(other) || distance(other) > LOSES) return false;
        prey = other;
        return true;
    }

    private boolean isInTheOpen(EntitySmallAnimal one) {
        if (!one.isEntityAlive() || !one.onGround || isOutOfReach(one)) return false;
        return !Shelter.covered(
            Wildlife.of(fox.worldObj).look,
            (int) Math.floor(one.posX),
            (int) Math.floor(one.posY + 0.1),
            (int) Math.floor(one.posZ));
    }

    private boolean isOutOfReach(EntitySmallAnimal one) {
        return Math.abs(one.posY - fox.posY) > OUT_OF_REACH;
    }

    EntitySmallAnimal prey() {
        return prey;
    }

    Species quarry() {
        return ((Inhabitant) prey).species();
    }

    /** x and z of its prey, {@code null} once it has got away. */
    double[] target() {
        return isLost() ? null : new double[] { prey.posX, prey.posZ };
    }

    boolean isLost() {
        return !prey.isEntityAlive() || distance() > LOSES || isOutOfReach(prey);
    }

    double distance() {
        return distance(prey);
    }

    private double distance(Entity other) {
        return Math.hypot(other.posX - fox.posX, other.posZ - fox.posZ);
    }

    /** Is its prey running away? */
    boolean isNoticed() {
        double pace = Math.hypot(prey.posX - prey.prevPosX, prey.posZ - prey.prevPosZ);
        return pace > Weights.RUNNING_PACE;
    }

    /** Takes its prey if it is close enough. */
    boolean snap() {
        if (isLost() || distance() > SNAPS + (fox.width + prey.width) / 2) return false;
        Species species = quarry();
        fox.life()
            .vitals()
            .feed(
                fox.species()
                    .gain(species));
        fox.carry(species);
        Reports.caught(fox, prey);
        prey.setDead();
        return true;
    }

    void missed() {
        restUntil = fox.ticksExisted + AFTER_A_MISS
            + fox.getRNG()
                .nextInt(AFTER_A_MISS);
    }

    /** Nothing but spines. */
    void gaveUp() {
        missed();
        forgetsSpines = fox.ticksExisted + AFTER_A_HEDGEHOG;
    }

    boolean isCarrying() {
        return fox.carried() != null;
    }

    void finished() {
        Species eaten = fox.carried();
        if (eaten != null) EntityRemains.leave(fox, eaten, Carrion.LEFTOVERS);
        fox.carry(null);
        restUntil = fox.ticksExisted + AFTER_A_MEAL;
    }
}
