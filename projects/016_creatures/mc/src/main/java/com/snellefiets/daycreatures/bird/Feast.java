package com.snellefiets.daycreatures.bird;

import java.util.Random;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.place.EntityRemains;
import com.snellefiets.daycreatures.place.Hunters;
import com.snellefiets.daycreatures.seat.Seat;
import com.snellefiets.daycreatures.seat.SeatReader;

/** A crow and the remains it has found. It goes around them, step by step, and pecks. */
final class Feast {

    // In blocks
    static final double FINDS = 64;
    /** For one with a name, it does not go far. */
    private static final double NEAR_HOME = 24;
    static final double FEARS_FOXES = 9;
    /** From the middle of the remains to its feet. */
    private static final double AROUND = 0.75;
    private static final double AT_THE_TABLE = 1.8;
    private static final double STRIDE = 0.05;
    private static final double LEVEL = 1.1;
    /** So many directions it tries for a place to land. */
    private static final int DIRECTIONS = 8;
    // In ticks
    private static final int SHORTEST_BITE = 35;
    private static final int LONGEST_BITE = 70;
    /** How far it goes around between two bites, in radians. */
    private static final double FURTHER = 0.9;

    private final EntityBird bird;
    private final Aviary aviary;
    private final Humans humans;
    /** {@code null} if there is nothing to eat. */
    private EntityRemains remains;
    private boolean isSafe;
    private int pause;
    /** Where it stands or goes to, seen from the remains. */
    private double angle;
    private boolean walks;

    Feast(EntityBird bird, Aviary aviary, Humans humans) {
        this.bird = bird;
        this.aviary = aviary;
        this.humans = humans;
    }

    /** Twice a second is enough. */
    void look() {
        if (!(bird instanceof Inhabitant)) return;
        if (remains == null || remains.isRemoved()) {
            double[] home = bird.mind()
                .nature()
                .home();
            remains = bird.isWild() || home == null ? closest(bird.getX(), bird.getZ(), FINDS)
                : closest(home[0], home[1], NEAR_HOME);
        }
        isSafe = remains != null && humans.isCalm(remains.getX(), remains.getY(), remains.getZ())
            && Hunters.closest(remains, hunter -> hunter.species() == Species.FOX, FEARS_FOXES) == null;
    }

    private EntityRemains closest(double x, double z, double within) {
        return aviary.wildlife.leftovers.closest(x, z, within, one -> beside(one) != null);
    }

    /** Is there something left, even if somebody is in the way right now? */
    boolean isGoingOn() {
        return remains != null && !remains.isRemoved();
    }

    /** Does it want to go there? */
    boolean calls(Seat seat) {
        return isGoingOn() && isSafe && !isAtTheTable(seat);
    }

    boolean isAtTheTable(Seat seat) {
        return isGoingOn() && seat != null
            && seat.kind == Seat.Kind.GROUND
            && seat.distance(remains.getX(), remains.getZ()) <= AT_THE_TABLE;
    }

    /** Where to land, {@code null} if it cannot get there. */
    Seat place() {
        return isGoingOn() ? beside(remains) : null;
    }

    private Seat beside(EntityRemains one) {
        double start = bird.dice()
            .nextDouble() * Math.PI
            * 2;
        for (int i = 0; i < DIRECTIONS; i++) {
            double direction = start + Math.PI * 2 * i / DIRECTIONS;
            double x = one.getX() + Math.cos(direction) * AROUND;
            double z = one.getZ() + Math.sin(direction) * AROUND;
            Seat seat = SeatReader.anything(aviary.look, (int) Math.floor(x), (int) Math.floor(z));
            boolean suits = seat != null && seat.kind == Seat.Kind.GROUND && Math.abs(seat.y - one.getY()) <= LEVEL;
            if (suits) return new Seat(new double[] { x, seat.y, z }, Seat.Kind.GROUND, 0);
        }
        return null;
    }

    /** One tick at the table. @return where it stands now */
    Seat tick(Seat seat) {
        bird.setPose(BirdPose.GROUND);
        Random random = bird.dice();
        if (walks) {
            Seat next = step(seat);
            if (next != null) return next;
            walks = false;
            face(remains.getX() - seat.x, remains.getZ() - seat.z);
            pause = SHORTEST_BITE + random.nextInt(LONGEST_BITE - SHORTEST_BITE);
            swallow();
        } else if (pause-- <= 0) {
            angle = Math.atan2(seat.z - remains.getZ(), seat.x - remains.getX())
                + (random.nextDouble() * 2 - 1) * FURTHER;
            walks = true;
        }
        return seat;
    }

    /** @return {@code null} if it is there, or if it gets no further */
    private Seat step(Seat seat) {
        double x = remains.getX() + Math.cos(angle) * AROUND - seat.x;
        double z = remains.getZ() + Math.sin(angle) * AROUND - seat.z;
        double way = Math.hypot(x, z);
        if (way <= STRIDE) return null;
        double[] to = { seat.x + x / way * STRIDE, seat.z + z / way * STRIDE };
        if (!SeatReader.isLevel(aviary.look, seat, to, bird.kind.width / 2)) return null;
        face(x, z);
        bird.setPos(to[0], seat.y, to[1]);
        return new Seat(new double[] { to[0], seat.y, to[1] }, Seat.Kind.GROUND, 0);
    }

    private void face(double x, double z) {
        bird.setYRot(EntitySmallAnimal.yaw(x, z));
        bird.setXRot(0);
    }

    private void swallow() {
        Inhabitant eater = (Inhabitant) bird;
        eater.life()
            .vitals()
            .feed(remains.bite() * eater.species().habits.scavenges);
    }
}
