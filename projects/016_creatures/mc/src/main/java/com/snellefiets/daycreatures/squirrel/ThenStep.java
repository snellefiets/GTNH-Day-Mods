package com.snellefiets.daycreatures.squirrel;

import com.snellefiets.daycreatures.place.Result;

/** Something that is over at once, for example to note that the step before has worked. */
final class ThenStep extends Step {

    private final Runnable action;

    ThenStep(SquirrelMind mind, Runnable action) {
        super(mind);
        this.action = action;
    }

    @Override
    Result tick() {
        action.run();
        return Result.DONE;
    }

    @Override
    boolean leadsOn() {
        return false;
    }
}
