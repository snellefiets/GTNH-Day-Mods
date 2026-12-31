package com.snellefiets.daycreatures.bird;

import java.util.Random;

import com.snellefiets.daycreatures.seat.Seat;

/** What a bird does where it has landed: look around, preen, peck, sleep. */
final class Perching {

    // In ticks
    private static final int SHORTEST = 60;
    private static final int LONGEST = 240;
    private static final int PREENING = 60;
    private static final int PREENS_ONE_IN = 3;
    /** It turns by up to so many degrees to either side. */
    private static final int TURN = 70;

    private final EntityBird bird;
    private final Forager forager;
    private int left;

    Perching(EntityBird bird, Forager forager) {
        this.bird = bird;
        this.forager = forager;
    }

    void begin() {
        left = SHORTEST;
        bird.setHeight(bird.getY());
        bird.setXRot(0);
        bird.setPose(BirdPose.SIT);
    }

    void sleep() {
        bird.setPose(BirdPose.SLEEP);
    }

    /** One tick. @return where it stands now */
    Seat tick(Seat seat) {
        if (seat.kind == Seat.Kind.GROUND) {
            bird.setPose(BirdPose.GROUND);
            return forager.tick(seat);
        }
        if (left-- > 0) return seat;
        Random random = bird.dice();
        boolean preens = bird.pose() != BirdPose.PREEN && random.nextInt(PREENS_ONE_IN) == 0;
        bird.setPose(preens ? BirdPose.PREEN : BirdPose.SIT);
        left = preens ? PREENING : SHORTEST + random.nextInt(LONGEST - SHORTEST);
        if (!preens) bird.setYRot(bird.getYRot() + random.nextInt(2 * TURN + 1) - TURN);
        return seat;
    }
}
