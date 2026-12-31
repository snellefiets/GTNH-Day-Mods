package com.snellefiets.daycreatures.squirrel;

import com.snellefiets.daycreatures.place.Result;

/** One part of a plan, for example a climb. */
abstract class Step {

    final SquirrelMind mind;
    final EntitySquirrel animal;

    Step(SquirrelMind mind) {
        this.mind = mind;
        animal = mind.animal;
    }

    /** Once, right before the first tick. */
    void start() {}

    abstract Result tick();

    /** Does it prove that there is a way on from here? */
    boolean leadsOn() {
        return true;
    }

    /** Can it be dropped right now, because something frightened the animal? */
    boolean canStop() {
        return true;
    }
}
