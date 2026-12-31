package com.snellefiets.daycreatures.ground;

import java.util.function.BooleanSupplier;

import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.animal.Gaze;
import com.snellefiets.daycreatures.place.Result;

/** Stays in one place: eats, looks around, ducks or rests. */
final class StayAct extends Act {

    private static final int SECOND = 20;

    private final GroundPose pose;
    private final Gaze gaze;
    /** Asked again and again, {@code null} if only the time counts. */
    private BooleanSupplier over;
    private int ticks;

    private StayAct(EntityGroundAnimal animal, GroundPose pose) {
        super(animal);
        this.pose = pose;
        gaze = new Gaze(animal);
    }

    /** Between so many seconds and so many. */
    static StayAct seconds(EntityGroundAnimal animal, GroundPose pose, int least, int most) {
        StayAct stay = new StayAct(animal, pose);
        stay.ticks = SECOND * least + animal.getRNG()
            .nextInt(SECOND * (most - least) + 1);
        return stay;
    }

    static StayAct until(EntityGroundAnimal animal, GroundPose pose, BooleanSupplier over) {
        StayAct stay = new StayAct(animal, pose);
        stay.over = over;
        return stay;
    }

    StayAct watch(Entity entity) {
        gaze.watch(entity);
        return this;
    }

    @Override
    void start() {
        animal.getNavigator()
            .clearPathEntity();
        animal.setPose(pose);
    }

    @Override
    boolean isQuiet() {
        return true;
    }

    @Override
    Result tick() {
        // Whoever eats looks at its food, and whoever ducks does not move at all
        if (pose == GroundPose.SIT || pose == GroundPose.STAND) gaze.tick();
        boolean isOver = over == null ? --ticks <= 0 : over.getAsBoolean();
        return isOver ? Result.DONE : Result.RUNNING;
    }
}
