package com.snellefiets.daycreatures.squirrel;

import com.snellefiets.daycreatures.place.Pit;
import com.snellefiets.daycreatures.place.Result;

/** Up the wall of a pit and over its edge. */
final class ScrambleStep extends RailStep {

    private static final double RUN_SPEED = 0.2;

    private final Pit.Exit exit;

    ScrambleStep(SquirrelMind mind, Pit.Exit exit) {
        super(mind);
        this.exit = exit;
    }

    @Override
    boolean plan() {
        for (int[] cell : exit.way) run(cell[0] + 0.5, cell[1], cell[2] + 0.5);
        int[] foot = exit.way.get(exit.way.size() - 1);
        double close = 0.5 - animal.barkDistance();
        Leg climb = new Leg(
            foot[0] + 0.5 + exit.toWallX * close,
            exit.top,
            foot[2] + 0.5 + exit.toWallZ * close,
            CLIMB_SPEED,
            Pose.CLIMB_UP);
        climb.trunkX = exit.toWallX;
        climb.trunkZ = exit.toWallZ;
        climb.bursts = true;
        run(climb.x, foot[1], climb.z);
        legs.add(climb);
        run(foot[0] + 0.5 + exit.toWallX, exit.top, foot[2] + 0.5 + exit.toWallZ);
        return true;
    }

    private void run(double x, double y, double z) {
        legs.add(new Leg(x, y, z, RUN_SPEED, Pose.RUN));
    }

    /** This is no tree. */
    @Override
    boolean stillHolds() {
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
