package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import com.snellefiets.daycreatures.place.Result;

/** What a squirrel does one after the other. */
final class Agenda {

    private final Setbacks setbacks;
    private final Deque<Step> plan = new ArrayDeque<>();
    /** What it does right now. */
    private Step step;

    Agenda(Setbacks setbacks) {
        this.setbacks = setbacks;
    }

    boolean isSitting() {
        return step instanceof SitStep;
    }

    boolean isWalking() {
        return step instanceof WalkStep;
    }

    /** Can everything be dropped right now? */
    boolean canStop() {
        return step == null || step.canStop();
    }

    void add(Step last) {
        plan.add(last);
    }

    void addAll(List<Step> last) {
        plan.addAll(last);
    }

    void clear() {
        plan.clear();
        step = null;
    }

    /** Does this at once, and then goes on where it was. */
    void interrupt(Step first) {
        plan.addFirst(step);
        step = first;
        step.start();
    }

    /** @return {@code DONE} if there is nothing left to do, {@code FAILED} if the current step did not work */
    Result tick() {
        if (step == null) {
            step = plan.poll();
            if (step == null) return Result.DONE;
            step.start();
        }
        Result result = step.tick();
        if (result == Result.RUNNING) return result;
        if (result == Result.DONE && step.leadsOn()) setbacks.gotOn();
        step = null;
        return result == Result.FAILED ? result : Result.RUNNING;
    }

    @Override
    public String toString() {
        return step == null ? "-"
            : step.getClass()
                .getSimpleName();
    }
}
