package com.snellefiets.daycreatures.ground;

import java.util.function.Supplier;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Waters.Way;
import com.snellefiets.daycreatures.swim.Hideaway;

/** Dives away from somebody, again and again until it is far enough. */
final class SwimAwayAct extends Act {

    /** In blocks per tick, faster than any human swims. */
    private static final double SPEED = 0.3;
    private static final int MOST_DIVES = 5;

    private final EntityOtter otter;
    /** x and z. */
    private final Supplier<double[]> danger;
    private final double safe;
    private Act dive;
    private int dives;

    /** @param safe in blocks */
    SwimAwayAct(EntityOtter otter, Supplier<double[]> danger, double safe) {
        super(otter);
        this.otter = otter;
        this.danger = danger;
        this.safe = safe;
    }

    @Override
    double[] target() {
        return dive == null ? null : dive.target();
    }

    @Override
    Result tick() {
        if (dive == null) {
            if (dives > 0 && (isSafe() || dives >= MOST_DIVES)) return Result.DONE;
            dives++;
            dive = new DiveAct(otter, this::hideaway, SPEED);
            dive.start();
        }
        Result result = dive.tick();
        if (result == Result.DONE) dive = null;
        return result == Result.FAILED ? Result.FAILED : Result.RUNNING;
    }

    private boolean isSafe() {
        double[] from = danger.get();
        return Math.hypot(otter.getX() - from[0], otter.getZ() - from[1]) >= safe;
    }

    private double[] hideaway() {
        Swimmer swimmer = otter.swimmer();
        double[] here = swimmer.here();
        return Hideaway.choose(
            new double[] { here[0], here[2] },
            danger.get(),
            (angle, furthest) -> swimmer.waters.open(here, angle, furthest, Way.UNDER_WATER));
    }
}
