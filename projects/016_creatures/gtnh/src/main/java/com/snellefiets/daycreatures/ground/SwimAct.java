package com.snellefiets.daycreatures.ground;

import java.util.function.Supplier;

import com.snellefiets.daycreatures.place.Result;

/** At the surface to a place, normally or on its back. */
final class SwimAct extends WaterAct {

    static final double THERE = 0.8;

    private final Supplier<double[]> choice;
    private final GroundPose pose;
    private final double speed;
    /** Arrived at this distance, in blocks. */
    private double stop = THERE;
    private double[] target;

    /**
     * @param choice x and z or {@code null}, only asked when it sets out
     * @param pose   {@code SWIM} or {@code FLOAT}
     * @param speed  in blocks per tick
     */
    SwimAct(EntityOtter otter, Supplier<double[]> choice, GroundPose pose, double speed) {
        super(otter);
        this.choice = choice;
        this.pose = pose;
        this.speed = speed;
    }

    SwimAct stopAt(double distance) {
        stop = distance;
        return this;
    }

    @Override
    void start() {
        super.start();
        animal.setPose(pose);
        target = choice.get();
    }

    @Override
    Result swim() {
        if (target == null || isThere()) return Result.DONE;
        swimmer.swim(target, speed, 0);
        return Result.RUNNING;
    }

    /** Whoever comes from below has to be up first, and not under the ice. */
    private boolean isThere() {
        return swimmer.distance(target) <= stop && swimmer.isAtSurface() && swimmer.hasAir();
    }

    @Override
    double[] target() {
        return target;
    }
}
