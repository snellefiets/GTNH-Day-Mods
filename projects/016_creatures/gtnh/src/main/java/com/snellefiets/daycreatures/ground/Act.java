package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.place.Result;

/** One part of a plan, for example the way to a flower. */
abstract class Act {

    final EntityGroundAnimal animal;

    Act(EntityGroundAnimal animal) {
        this.animal = animal;
    }

    /** Once, right before the first tick. */
    void start() {}

    abstract Result tick();

    /** Where it takes the animal, as x and z, {@code null} if it stays where it is. */
    double[] target() {
        return null;
    }

    /** Does it stay where it is? */
    boolean isQuiet() {
        return false;
    }

    /** Can it be dropped right now, because something frightened the animal? */
    boolean canStop() {
        return true;
    }
}
