package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.place.Result;

/** An act in the water. It fails when the water is gone or something holds the animal. */
abstract class WaterAct extends Act {

    private static final int CHECK_TICKS = 40;
    /** In blocks between two checks. */
    private static final double STUCK = 0.2;

    final Swimmer swimmer;
    private int ticks;
    private double lastX = Double.MAX_VALUE;
    private double lastY;
    private double lastZ;

    WaterAct(EntityOtter otter) {
        super(otter);
        swimmer = otter.swimmer();
    }

    @Override
    void start() {
        if (swimmer.isInWater()) swimmer.enter();
    }

    @Override
    final Result tick() {
        if (!swimmer.isInWater()) {
            animal.setPose(GroundPose.STAND);
            return Result.FAILED;
        }
        Result result = swim();
        return result == Result.RUNNING && getsSomewhere() && isStuck() ? Result.FAILED : result;
    }

    abstract Result swim();

    /** Does it want to be somewhere else? */
    boolean getsSomewhere() {
        return true;
    }

    private boolean isStuck() {
        if (++ticks % CHECK_TICKS != 0) return false;
        double moved = Math.abs(animal.getX() - lastX) + Math.abs(animal.getY() - lastY)
            + Math.abs(animal.getZ() - lastZ);
        lastX = animal.getX();
        lastY = animal.getY();
        lastZ = animal.getZ();
        return moved < STUCK;
    }
}
