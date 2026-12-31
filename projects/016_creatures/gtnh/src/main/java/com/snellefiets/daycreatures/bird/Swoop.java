package com.snellefiets.daycreatures.bird;

import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.ground.EntityMouse;
import com.snellefiets.daycreatures.life.LifeTask;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.order.Reports;

/** How an owl takes a mouse: it glides down to it and grabs. There are no dice, it gets whom it reaches. */
final class Swoop {

    // In blocks
    private static final double HEARS = 28;
    private static final double LOSES = 34;
    /** Between its feet and the mouse. */
    private static final double GRABS = 0.8;
    // In ticks
    private static final int STEERS_EVERY = 4;
    private static final int AFTER_A_MEAL = 3 * 60 * 20;
    private static final int AFTER_A_MISS = 30 * 20;

    private final EntityOwl owl;
    private final Aviary aviary;
    private final Humans humans;
    private final Flight flight;
    private EntityMouse prey;
    private int restUntil;

    Swoop(EntityOwl owl, Aviary aviary, Humans humans, Flight flight) {
        this.owl = owl;
        this.aviary = aviary;
        this.humans = humans;
        this.flight = flight;
    }

    boolean isUnderWay() {
        return prey != null;
    }

    /** @return whether it is on its way down to a mouse now */
    boolean begins() {
        if (owl.ticksExisted < restUntil || !isHungry()) return false;
        EntityMouse mouse = closest();
        if (mouse == null || !flight.start(place(mouse), null)) return false;
        flight.hurry();
        prey = mouse;
        return true;
    }

    private boolean isHungry() {
        return !LifeTask.goesOn(owl.worldObj) || owl.life()
            .vitals().fed < Weights.SATED;
    }

    private EntityMouse closest() {
        EntityMouse closest = null;
        double shortest = HEARS;
        for (Member member : aviary.wildlife.members(Species.MOUSE)) {
            double distance = Math.hypot(member.x - owl.posX, member.z - owl.posZ);
            if (member.named || distance >= shortest) continue;
            Entity one = owl.worldObj.getEntityByID(member.number);
            if (!(one instanceof EntityMouse) || !isInTheOpen((EntityMouse) one)) continue;
            shortest = distance;
            closest = (EntityMouse) one;
        }
        return closest;
    }

    private boolean isInTheOpen(EntityMouse mouse) {
        int top = aviary.look.top((int) Math.floor(mouse.posX), (int) Math.floor(mouse.posZ));
        return mouse.isEntityAlive() && !mouse.isInCover()
            && top <= mouse.posY + 0.1
            && humans.isCalm(mouse.posX, mouse.posY, mouse.posZ);
    }

    private static double[] place(EntityMouse mouse) {
        return new double[] { mouse.posX, mouse.posY, mouse.posZ };
    }

    /** One tick on its way down. Afterwards it may be over, look at {@link #isUnderWay}. */
    void tick() {
        boolean isLost = !prey.isEntityAlive() || owl.getDistanceToEntity(prey) > LOSES || flight.isBlocked();
        if (isLost) {
            miss();
            return;
        }
        if (owl.ticksExisted % STEERS_EVERY == 0 && isInTheOpen(prey)) flight.turnTo(place(prey));
        boolean isDown = flight.move();
        if (owl.getDistanceToEntity(prey) <= GRABS && !prey.isInCover()) {
            grab();
        } else if (isDown) {
            miss();
        }
    }

    private void grab() {
        owl.life()
            .vitals()
            .feed(
                owl.species()
                    .gain(Species.MOUSE));
        owl.pickUpMouse();
        Reports.caught(owl, prey);
        prey.setDead();
        restUntil = owl.ticksExisted + AFTER_A_MEAL;
        end();
    }

    private void miss() {
        restUntil = owl.ticksExisted + AFTER_A_MISS
            + owl.getRNG()
                .nextInt(AFTER_A_MISS);
        end();
    }

    /** Somebody is in the way, or it is over. */
    void end() {
        if (prey == null) return;
        prey = null;
        flight.stop();
    }
}
