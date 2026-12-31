package com.snellefiets.daycreatures.squirrel;

import java.util.function.BooleanSupplier;

import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.animal.Gaze;
import com.snellefiets.daycreatures.place.Result;

/** Stays in one place, in a tree or on the ground: sits, nibbles, sleeps or watches somebody. */
final class SitStep extends Step {

    /** So often it notices that the bark or the ground is gone, in ticks. */
    private static final int CHECK_EVERY = 10;

    private final Pose pose;
    private final BooleanSupplier over;
    private final Gaze gaze;
    private int ticks;

    private SitStep(SquirrelMind mind, Pose pose, BooleanSupplier over) {
        super(mind);
        this.pose = pose;
        this.over = over;
        gaze = new Gaze(animal);
    }

    static SitStep until(SquirrelMind mind, Pose pose, BooleanSupplier over) {
        return new SitStep(mind, pose, over);
    }

    static SitStep seconds(SquirrelMind mind, Pose pose, int least, int most) {
        SitStep step = new SitStep(mind, pose, null);
        step.ticks = 20 * least + mind.random()
            .nextInt(20 * (most - least) + 1);
        return step;
    }

    static SitStep ticks(SquirrelMind mind, Pose pose, int ticks) {
        SitStep step = new SitStep(mind, pose, null);
        step.ticks = ticks;
        return step;
    }

    SitStep watch(Entity entity) {
        gaze.watch(entity);
        return this;
    }

    @Override
    boolean leadsOn() {
        return false;
    }

    @Override
    void start() {
        if (!animal.isAttached()) {
            animal.getNavigator()
                .clearPathEntity();
        }
        // Not even in the crown: it holds on to the bark
        boolean onBark = animal.isAttached() && !mind.grip.inCrown();
        if (onBark && pose != Pose.SLEEP) {
            if (!animal.getPose()
                .climbing()) {
                animal.setPose(Pose.CLIMB_UP);
            }
        } else {
            animal.setPose(pose);
        }
    }

    @Override
    Result tick() {
        if (animal.ticksExisted % CHECK_EVERY == 0) {
            if (animal.isAttached() && !mind.grip.stillHolds()) return Result.FAILED;
            // It sat down at the edge and has slipped in
            if (!animal.isAttached() && Rescue.isSinking(mind)) return Result.DONE;
        }
        if (pose != Pose.SLEEP) gaze.tick();
        if (over != null) return over.getAsBoolean() ? Result.DONE : Result.RUNNING;
        return --ticks <= 0 ? Result.DONE : Result.RUNNING;
    }
}
