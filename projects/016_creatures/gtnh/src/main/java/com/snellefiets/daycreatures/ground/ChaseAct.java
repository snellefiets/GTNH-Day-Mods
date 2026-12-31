package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Walker;
import com.snellefiets.daycreatures.place.Walker.Gait;

/** Sprints after its prey until it is out of breath. */
final class ChaseAct extends Act {

    private static final int LEAST_BREATH = 60;
    private static final int MOST_BREATH = 110;
    /** So often it corrects its way, in ticks. */
    private static final int LOOKS_TICKS = 6;
    /** With this lead its prey has got away, in blocks. */
    private static final double TOO_FAR = 14;
    private static final double RIGHT_THERE = 0.1;

    private final Hunt hunt;
    private final Walker walker;
    private int breath;

    ChaseAct(EntityFox fox) {
        super(fox);
        hunt = fox.hunt();
        walker = new Walker(fox, hunt::target, new Gait(fox.manners.chases, RIGHT_THERE, RIGHT_THERE));
        breath = LEAST_BREATH + fox.getRNG()
            .nextInt(MOST_BREATH - LEAST_BREATH + 1);
    }

    @Override
    void start() {
        animal.setPose(GroundPose.STAND);
    }

    @Override
    Result tick() {
        if (hunt.snap()) return Result.DONE;
        if (--breath <= 0 || hunt.isLost() || hunt.distance() > TOO_FAR) return fail();
        if (breath % LOOKS_TICKS == 0) walker.turn();
        return walker.tick() == Result.FAILED ? fail() : Result.RUNNING;
    }

    private Result fail() {
        hunt.missed();
        return Result.FAILED;
    }
}
