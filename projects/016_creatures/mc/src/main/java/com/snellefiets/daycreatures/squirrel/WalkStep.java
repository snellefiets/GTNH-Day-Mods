package com.snellefiets.daycreatures.squirrel;

import java.util.function.Supplier;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Walker;
import com.snellefiets.daycreatures.place.Walker.Gait;

/** Runs over the ground. */
final class WalkStep extends Step {

    static final double STROLL = 0.95;
    static final double HURRY = 1.35;

    private final Walker walker;

    /**
     * @param target      x and z, {@code null} once it is gone
     * @param stop        arrived at this distance
     * @param closeEnough also arrived at this distance, if there is no way closer
     */
    WalkStep(SquirrelMind mind, Supplier<double[]> target, double speed, double stop, double closeEnough) {
        super(mind);
        walker = new Walker(animal, target, new Gait(speed, stop, closeEnough));
    }

    @Override
    void start() {
        animal.setPose(Pose.RUN);
        walker.resume();
    }

    @Override
    Result tick() {
        return walker.tick();
    }
}
