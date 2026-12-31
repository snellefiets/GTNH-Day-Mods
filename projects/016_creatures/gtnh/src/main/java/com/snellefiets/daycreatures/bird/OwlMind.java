package com.snellefiets.daycreatures.bird;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.place.Alarms.Alarm;
import com.snellefiets.daycreatures.seat.Seat;
import com.snellefiets.daycreatures.seat.SeatReader;

/** Decides what an owl does next: by day it sleeps in a crown, at night it waits, listens and swoops down. */
public final class OwlMind {

    // In ticks
    private static final int LOOK_EVERY = 10;
    private static final int RETRY = 60;
    private static final int SHORTEST_WAIT = 12 * 20;
    private static final int LONGEST_WAIT = 45 * 20;
    private static final int EATS = 9 * 20;
    private static final int ON_THE_GROUND = 30;
    /** So long it bears being scolded before it looks for another tree. */
    private static final int PATIENCE = 10 * 20;
    /** This far away from home it is on its way to a new one, in blocks. */
    private static final double ELSEWHERE = 96;
    private static final double IN_THE_CROWN = 0.6;

    private final EntityOwl owl;
    private final Member member;
    private final Nature nature;
    // Only there once it lives in a world
    private Aviary aviary;
    private Humans humans;
    private PlaceSearch search;
    private Flight flight;
    private Swoop swoop;
    private OwlHead head;
    /** Where it sits, {@code null} in the air. */
    private Seat seat;
    /** Until it does something else. */
    private int left = SHORTEST_WAIT;
    /** It has found no place to go to, and tries again after that. */
    private int retry;
    private int scolded;
    /** Somebody has come too close, x, y and z. */
    private double[] danger;

    OwlMind(EntityOwl owl) {
        this.owl = owl;
        member = new Member(owl.getEntityId());
        nature = new Nature(owl.getRNG());
    }

    Member member() {
        return member;
    }

    Nature nature() {
        return nature;
    }

    /** Where it sits, {@code null} in the air. */
    public Seat seat() {
        return seat;
    }

    /** Is it on its way down to a mouse? */
    public boolean isSwooping() {
        return swoop != null && swoop.isUnderWay();
    }

    /** It has a new home. */
    void moves() {
        if (search != null) search.stayAround(home());
    }

    private double[] home() {
        return owl.life()
            .home();
    }

    /** Somebody or something has hurt it. */
    void frighten(Entity attacker) {
        if (aviary == null) return;
        Entity by = attacker == null ? owl : attacker;
        danger = new double[] { by.posX, by.posY, by.posZ };
        swoop.end();
    }

    boolean isFleeing() {
        return flight != null && flight.isHurried();
    }

    // Every tick -------------------------------------------------------------------------------

    void tick() {
        if (aviary == null) wakeUp(Aviary.of(owl.worldObj));
        if ((owl.ticksExisted + owl.getEntityId()) % LOOK_EVERY == 0) lookAround();
        if (owl.isDead) return;
        if (swoop.isUnderWay()) {
            swoop.tick();
            if (!swoop.isUnderWay()) touchDown();
        } else if (flight.isUnderWay()) {
            fly();
        } else {
            sit();
        }
        if (seat == null) head.lookAhead();
    }

    private void wakeUp(Aviary aviary) {
        this.aviary = aviary;
        humans = new Humans(owl, aviary);
        search = new PlaceSearch(owl, aviary, humans);
        flight = new Flight(owl, aviary);
        swoop = new Swoop(owl, aviary, humans, flight);
        head = new OwlHead(owl, humans);
        search.stayAround(home());
        owl.setPose(BirdPose.FLY);
        Seat crown = SeatReader.crown(aviary.look, blockX(), blockZ());
        if (crown != null && Math.abs(crown.y - owl.posY) <= IN_THE_CROWN) {
            land(crown);
        } else {
            touchDown();
        }
    }

    private int blockX() {
        return MathHelper.floor_double(owl.posX);
    }

    private int blockZ() {
        return MathHelper.floor_double(owl.posZ);
    }

    private void lookAround() {
        // On its way to somewhere else it has already thought of that
        danger = seat == null && !swoop.isUnderWay() ? null : humans.danger();
        if (danger != null) swoop.end();
        if (seat == null) {
            if (isMovingAway() && humans.isOutOfSight()) leave();
            return;
        }
        if (!SeatReader.holds(aviary.look, seat)) seat = null;
        owl.life()
            .carryOut();
        Alarm alarm = aviary.wildlife.alarms.heardAt(owl.posX, owl.posZ, owl.worldObj.getTotalWorldTime());
        if (alarm != null && alarm.danger == owl.getEntityId()) scolded += LOOK_EVERY;
    }

    /** Is its new home too far away for one flight? */
    private boolean isMovingAway() {
        return owl.isWild() && Math.hypot(home()[0] - owl.posX, home()[1] - owl.posZ) > ELSEWHERE;
    }

    private void leave() {
        owl.life()
            .leave();
    }

    private void fly() {
        if (flight.isBlocked()) {
            flight.stop();
            return;
        }
        if (!flight.move()) return;
        Seat there = flight.goal();
        flight.stop();
        // Otherwise it has got to the end of the loaded world
        if (there == null && isMovingAway() && !humans.areWatching()) leave();
        if (there != null && SeatReader.holds(aviary.look, there)) land(there);
    }

    /** It is on the ground or just above it. With a mouse it goes up again at once. */
    private void touchDown() {
        Seat below = SeatReader.anything(aviary.look, blockX(), blockZ());
        if (below != null && Math.abs(below.y - owl.posY) <= 1 && !owl.carriesMouse()) land(below);
    }

    private void land(Seat there) {
        seat = there;
        member.stay();
        owl.setPosition(there.x, there.y, there.z);
        owl.setHeight(there.y);
        owl.rotationPitch = 0;
        owl.setPose(BirdPose.SIT);
        left = howLong();
        owl.told.landed(there);
    }

    private int howLong() {
        if (seat.kind == Seat.Kind.GROUND) return ON_THE_GROUND;
        if (owl.carriesMouse()) return EATS;
        return SHORTEST_WAIT + owl.getRNG()
            .nextInt(LONGEST_WAIT - SHORTEST_WAIT);
    }

    // Sitting ----------------------------------------------------------------------------------

    private void sit() {
        left--;
        boolean isDay = owl.worldObj.isDaytime();
        if (danger != null || seat == null || isMovingAway() || owl.told.goal() != null) {
            setOut();
        } else if (owl.carriesMouse()) {
            eat();
        } else if (isDay && seat.kind == Seat.Kind.CROWN && scolded < PATIENCE) {
            owl.setPose(BirdPose.SLEEP);
        } else {
            wakes(isDay);
        }
    }

    private void eat() {
        owl.setPose(BirdPose.EAT);
        if (left <= 0) owl.swallowMouse();
        if (left <= 0 || seat.kind == Seat.Kind.GROUND) setOut();
    }

    private void wakes(boolean isDay) {
        owl.setPose(BirdPose.SIT);
        head.tick();
        if (left <= 0 || scolded >= PATIENCE) {
            setOut();
        } else if (!isDay && left % LOOK_EVERY == 0 && aviary.takePath() && swoop.begins()) {
            takeOff();
        }
    }

    private void setOut() {
        if (retry-- > 0 || !aviary.takePath()) return;
        if (isMovingAway()) {
            double[] way = { home()[0] - owl.posX, home()[1] - owl.posZ };
            double length = Math.hypot(way[0], way[1]);
            if (flight.startAway(new double[] { way[0] / length, way[1] / length })) {
                takeOff();
            } else {
                retry = RETRY;
            }
            return;
        }
        Seat there = danger == null ? next() : search.refuge(danger, null);
        if (there == null || !flight.start(there)) {
            if (danger == null && there != null) owl.told.foundNoWay();
            retry = RETRY;
            return;
        }
        if (danger != null) flight.hurry();
        member.setOut(there.x, there.z, owl.worldObj.getTotalWorldTime());
        takeOff();
    }

    private Seat next() {
        if (owl.told.goal() != null) return owl.told.goal();
        boolean hides = owl.worldObj.isDaytime() || owl.carriesMouse();
        Seat there = hides ? search.crown() : search.lookout();
        if (there == null) there = hides ? search.lookout() : search.crown();
        return there == null ? search.next(Goal.EXPLORE) : there;
    }

    private void takeOff() {
        seat = null;
        danger = null;
        scolded = 0;
        retry = 0;
        owl.setPose(BirdPose.FLY);
    }
}
