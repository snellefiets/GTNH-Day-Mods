package com.snellefiets.daycreatures.ground;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import com.snellefiets.daycreatures.place.Result;

/** Only decides what to do when it is its turn, and waits until that is possible. */
final class LaterAct extends Act {

    private final BooleanSupplier isReady;
    private final Supplier<Act> next;
    private Act act;

    /** @param next returns {@code null} if that is not possible from where the animal is by then */
    LaterAct(EntityGroundAnimal animal, BooleanSupplier isReady, Supplier<Act> next) {
        super(animal);
        this.isReady = isReady;
        this.next = next;
    }

    @Override
    Result tick() {
        if (act == null) {
            if (!isReady.getAsBoolean()) return Result.RUNNING;
            act = next.get();
            if (act == null) return Result.FAILED;
            act.start();
        }
        return act.tick();
    }

    @Override
    boolean canStop() {
        return act == null || act.canStop();
    }
}
