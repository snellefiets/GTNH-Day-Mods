package com.snellefiets.daycreatures.bird;

import java.util.Random;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.seat.Seat;
import com.snellefiets.daycreatures.seat.SeatReader;

/** Looks for food on the ground: a few steps, a break to peck, a few steps in another direction. */
final class Forager {

    // Distances in blocks, times in ticks
    private static final double HOP = 0.22;
    private static final int HOP_EVERY = 6;
    private static final double STRIDE = 0.05;
    private static final int SHORTEST_BREAK = 20;
    private static final int LONGEST_BREAK = 70;
    private static final int STEPS = 5;
    /** So many hops take as long as one step of a crow. */
    private static final int TICKS_PER_STEP = 10;
    /** It turns by up to half a circle in all. */
    private static final double TURN = Math.PI / 2;

    private final EntityBird bird;
    private final Aviary aviary;
    private final Humans humans;
    private int pause = SHORTEST_BREAK;
    private int walk;
    private double direction;

    Forager(EntityBird bird, Aviary aviary, Humans humans) {
        this.bird = bird;
        this.aviary = aviary;
        this.humans = humans;
    }

    /** One tick. @return where it stands now */
    Seat tick(Seat seat) {
        Random random = bird.getRNG();
        if (walk <= 0) {
            if (pause-- > 0) return seat;
            pause = SHORTEST_BREAK + random.nextInt(LONGEST_BREAK - SHORTEST_BREAK);
            walk = (1 + random.nextInt(STEPS)) * TICKS_PER_STEP;
            direction += (random.nextDouble() * 2 - 1) * TURN;
        }
        walk--;
        if (!bird.kind.isCrow() && walk % HOP_EVERY != 0) return seat;
        Seat next = step(seat, bird.kind.isCrow() ? STRIDE : HOP);
        if (next != null) return next;
        walk = 0;
        direction += Math.PI / 2;
        return seat;
    }

    private Seat step(Seat seat, double length) {
        double x = seat.x + Math.cos(direction) * length;
        double z = seat.z + Math.sin(direction) * length;
        if (!SeatReader.isLevel(aviary.look, seat, new double[] { x, z }, bird.kind.width / 2)) return null;
        if (!humans.isCalm(x, seat.y, z) && humans.isCalm(seat)) return null;
        bird.rotationYaw = EntitySmallAnimal.yaw(x - seat.x, z - seat.z);
        bird.rotationPitch = 0;
        bird.setPosition(x, seat.y, z);
        return new Seat(new double[] { x, seat.y, z }, Seat.Kind.GROUND, 0);
    }
}
