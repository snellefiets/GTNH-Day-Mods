package com.snellefiets.daycreatures.squirrel;

import com.snellefiets.daycreatures.place.Result;

/** One leap out of water, mud or quicksand, onto firm ground or at least closer to it. */
final class HopStep extends RailStep {

    private final double[] goal;

    /** @param goal x, y and z */
    HopStep(SquirrelMind mind, double[] goal) {
        super(mind);
        this.goal = goal;
    }

    @Override
    boolean plan() {
        double distance = Math.hypot(goal[0] - animal.getX(), goal[2] - animal.getZ());
        leap(goal[0], goal[1], goal[2], distance);
        return true;
    }

    @Override
    Result arrive() {
        mind.letGo();
        return Result.DONE;
    }

    @Override
    boolean canStop() {
        return false;
    }
}
