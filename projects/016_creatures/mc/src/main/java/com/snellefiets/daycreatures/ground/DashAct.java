package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Walker;
import com.snellefiets.daycreatures.place.Walker.Gait;

/** Runs away in zigzags until it is far enough. */
final class DashAct extends Act {

    /** From the direct way out to one side, in degrees. */
    private static final int LEAST_TURN = 20;
    private static final int MOST_TURN = 50;
    private static final int MOST_LEGS = 9;
    /** At a turn it does not slow down, in blocks. */
    private static final double CUT = 1.5;
    private static final double ANYWHERE = 100;

    private final Senses senses;
    private final Manners manners;
    private Walker leg;
    private int legs;
    /** 1 or -1. */
    private int side;

    DashAct(EntityGroundAnimal animal, Senses senses) {
        super(animal);
        this.senses = senses;
        manners = animal.manners;
        side = animal.dice()
            .nextBoolean() ? 1 : -1;
    }

    @Override
    void start() {
        animal.setPose(GroundPose.STAND);
    }

    @Override
    Result tick() {
        if (leg == null) {
            if (isFarEnough()) return Result.DONE;
            leg = nextLeg();
        }
        if (leg.tick() != Result.RUNNING) leg = null;
        return Result.RUNNING;
    }

    private boolean isFarEnough() {
        if (legs >= MOST_LEGS) return true;
        return legs >= manners.fewestLegs && senses.distanceToDanger() >= manners.safe;
    }

    private Walker nextLeg() {
        legs++;
        side = -side;
        int turn = LEAST_TURN + animal.dice()
            .nextInt(MOST_TURN - LEAST_TURN + 1);
        double away = senses.awayFromDanger();
        double[] feet = { animal.getX(), animal.getY(), animal.getZ() };
        int blocks = (int) Math.ceil(manners.leg);
        double angle = animal.room()
            .around(feet, away + Math.toRadians(side * turn), away, blocks);
        double[] to = { animal.getX() + Math.cos(angle) * manners.leg, animal.getZ() + Math.sin(angle) * manners.leg };
        return new Walker(animal, () -> to, new Gait(manners.flees, CUT, ANYWHERE));
    }
}
