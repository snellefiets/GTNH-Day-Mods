package com.snellefiets.daycreatures.ground;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Supplier;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Walker.Gait;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.swim.Crossing;

/** To a place over land and water: walks, slides in, swims, climbs out, walks on. */
final class WayAct extends Act {

    /** So fast it swims at the speed of a normal walk, in blocks per tick. */
    static final double SWIMS = 0.15;

    /** A walk may end this far from where it was meant to, in blocks. */
    private static final double CLOSE_ENOUGH = 2;

    private final EntityOtter otter;
    private final Supplier<double[]> choice;
    private final Gait gait;
    private final Swimmer swimmer;
    private final Crossing crossing;
    private final Deque<Act> stage = new ArrayDeque<>();
    private Act act;
    private double[] target;

    /** @param choice x and z or {@code null}. Asked before each stage, it may move */
    WayAct(EntityOtter otter, Supplier<double[]> choice, Gait gait) {
        super(otter);
        this.otter = otter;
        this.choice = choice;
        this.gait = gait;
        swimmer = otter.swimmer();
        crossing = new Crossing(Wildlife.of(otter.level()).look, swimmer.waters);
    }

    @Override
    double[] target() {
        return target;
    }

    @Override
    boolean canStop() {
        return act == null || act.canStop();
    }

    @Override
    Result tick() {
        if (act == null) {
            Result result = stage.isEmpty() ? nextStage() : Result.RUNNING;
            if (result != Result.RUNNING) return result;
            act = stage.poll();
            if (act == null) return Result.RUNNING;
            act.start();
        }
        Result result = act.tick();
        if (result == Result.RUNNING) return isThere() && act.canStop() ? Result.DONE : Result.RUNNING;
        act = null;
        if (result == Result.FAILED) stage.clear();
        return Result.RUNNING;
    }

    private boolean isThere() {
        return target != null && distance(target) <= gait.stop;
    }

    private double distance(double[] to) {
        return Math.hypot(to[0] - otter.getX(), to[1] - otter.getZ());
    }

    private Result nextStage() {
        target = choice.get();
        if (target == null || isThere()) return Result.DONE;
        double distance = distance(target);
        if (crossing.givesUp(distance)) return distance <= gait.closeEnough ? Result.DONE : Result.FAILED;
        double[] feet = { otter.getX(), otter.getY(), otter.getZ() };
        plan(otter.swims() ? crossing.inWater(swimmer.here(), target) : crossing.onLand(feet, target));
        return Result.RUNNING;
    }

    private void plan(Crossing.Stage next) {
        switch (next.kind) {
            case WALK:
                stage.add(new WalkAct(otter, next.to, new Gait(gait.speed, Math.min(gait.stop, 1), CLOSE_ENOUGH)));
                break;
            case ENTER:
                stage.addAll(
                    otter.waterSpots()
                        .intoWater(next.to, gait.speed));
                break;
            case SWIM:
                stage.add(new SwimAct(otter, () -> next.to, GroundPose.SWIM, gait.speed * SWIMS));
                break;
            case LAND:
                stage.addAll(
                    otter.waterSpots()
                        .ashore(next.to, gait.speed * SWIMS));
                break;
            default:
                // Without a bank it tries again until it gives up
        }
    }
}
