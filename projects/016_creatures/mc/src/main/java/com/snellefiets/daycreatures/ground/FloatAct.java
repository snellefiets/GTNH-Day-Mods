package com.snellefiets.daycreatures.ground;

import java.util.function.BooleanSupplier;

import net.minecraft.world.entity.Entity;

import com.snellefiets.daycreatures.animal.Gaze;
import com.snellefiets.daycreatures.place.Result;

/** Stays in one place at the surface: on its back, or upright with only its head above the water. */
final class FloatAct extends WaterAct {

    private static final int SECOND = 20;
    /** The current carries it this part of its own speed, in blocks per tick. */
    private static final double CARRIED = 0.05;
    /** Even in a still lake it does not lie like nailed down, in blocks per tick. */
    private static final double SWAY = 0.004;
    private static final double SWAY_PACE = 0.013;
    private static final double SWIMS_BACK = 0.05;
    private static final double BACK = 0.5;

    private final GroundPose pose;
    private final BooleanSupplier over;
    private final Gaze gaze;
    /** {@code null} if it looks here and there. */
    private Entity watched;
    /** It lets itself be carried this far, in blocks. */
    private double drifts = 3;
    /** Where it was at the beginning, as x and z. */
    private double[] anchor;
    private boolean swimsBack;

    private FloatAct(EntityOtter otter, GroundPose pose, BooleanSupplier over) {
        super(otter);
        this.pose = pose;
        this.over = over;
        gaze = new Gaze(otter);
    }

    /** Between so many seconds and so many. */
    static FloatAct seconds(EntityOtter otter, GroundPose pose, int least, int most) {
        int[] left = { SECOND * least + otter.dice()
            .nextInt(SECOND * (most - least) + 1) };
        return new FloatAct(otter, pose, () -> --left[0] <= 0);
    }

    static FloatAct until(EntityOtter otter, GroundPose pose, BooleanSupplier over) {
        return new FloatAct(otter, pose, over);
    }

    FloatAct watch(Entity entity) {
        watched = entity;
        gaze.watch(entity);
        return this;
    }

    FloatAct driftsAtMost(double blocks) {
        drifts = blocks;
        return this;
    }

    @Override
    void start() {
        super.start();
        animal.setPose(pose);
        anchor = new double[] { animal.getX(), animal.getZ() };
    }

    @Override
    Result swim() {
        if (over.getAsBoolean()) return Result.DONE;
        double distance = swimmer.distance(anchor);
        swimsBack = distance > (swimsBack ? BACK : drifts);
        if (swimsBack) {
            swimmer.swim(anchor, SWIMS_BACK, 0);
        } else {
            drift();
        }
        // On its back it only sees the sky
        if (pose == GroundPose.SWIM) gaze.tick();
        if (watched != null && !swimsBack) swimmer.turnTo(watched);
        return Result.RUNNING;
    }

    private void drift() {
        double[] here = swimmer.here();
        double[] current = swimmer.waters.current(here[0], here[1], here[2]);
        double sway = animal.tickCount * SWAY_PACE;
        swimmer.drift(current[0] * CARRIED + Math.cos(sway) * SWAY, current[1] * CARRIED + Math.sin(sway) * SWAY);
    }

    @Override
    boolean getsSomewhere() {
        return false;
    }

    @Override
    boolean isQuiet() {
        return true;
    }
}
