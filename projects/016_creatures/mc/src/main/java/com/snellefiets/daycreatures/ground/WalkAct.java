package com.snellefiets.daycreatures.ground;

import java.util.function.Supplier;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Walker;
import com.snellefiets.daycreatures.place.Walker.Gait;

/** Hops or scurries to a place. */
final class WalkAct extends Act {

    private final Supplier<double[]> choice;
    private final Gait gait;
    private double[] target;
    /** {@code null} if there is nowhere to go. */
    private Walker walker;

    /** @param to as x and z */
    WalkAct(EntityGroundAnimal animal, double[] to, Gait gait) {
        this(animal, () -> to, gait);
    }

    /**
     * @param choice x and z or {@code null}, only asked when it sets out: until then somebody else may have gone to
     *               where it was free
     */
    WalkAct(EntityGroundAnimal animal, Supplier<double[]> choice, Gait gait) {
        super(animal);
        this.choice = choice;
        this.gait = gait;
    }

    @Override
    void start() {
        animal.setPose(GroundPose.STAND);
        target = choice.get();
        if (target != null) walker = new Walker(animal, () -> target, gait);
    }

    @Override
    Result tick() {
        return walker == null ? Result.DONE : walker.tick();
    }

    @Override
    double[] target() {
        return target;
    }
}
