package com.snellefiets.daycreatures.ground;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import com.snellefiets.daycreatures.order.Mission;
import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Wildlife;

/** Carries out what an animal was told. As long as it does, nothing frightens the animal, only water and mud do. */
final class Steering {

    private final EntityGroundAnimal animal;
    private final OrderPlans plans;
    private final Mission mission;
    private final Deque<Act> acts = new ArrayDeque<>();
    private Act act;
    /** The act is from before the order. How it ends does not matter any more. */
    private boolean isOld;

    Steering(EntityGroundAnimal animal) {
        this.animal = animal;
        plans = new OrderPlans(animal);
        mission = new Mission(animal);
    }

    /** @throws IllegalArgumentException with the reason if that is not possible */
    void take(Order next) {
        List<Act> first = plans.make(next);
        stop();
        mission.begin(next);
        acts.addAll(first);
    }

    void stop() {
        mission.drop();
        acts.clear();
        // From a leap it has to land first
        isOld = act != null && !act.canStop();
        if (act == null || isOld) return;
        act = null;
        animal.getNavigator()
            .clearPathEntity();
    }

    boolean leads() {
        return mission.order() != null || act != null;
    }

    /** {@code null} if there is none. */
    Order order() {
        return mission.order();
    }

    double[] target() {
        return act == null ? null : act.target();
    }

    void tick() {
        if (isOver()) return;
        if (act == null) {
            act = acts.remove();
            act.start();
        }
        Result result = act.tick();
        if (result == Result.RUNNING) return;
        act = null;
        boolean counts = !isOld && order() != null;
        isOld = false;
        if (!counts) return;
        if (result == Result.FAILED) {
            fail(whyNot());
        } else if (acts.isEmpty()) {
            finish();
        }
    }

    /** Finds out whether something else is more important now. */
    private boolean isOver() {
        if (order() == null || act != null && !act.canStop()) return false;
        if (Escape.isSinking(animal, Wildlife.of(animal.worldObj).look)) {
            fail("it has to get out of the water or the mud first");
        } else if (!mission.isLate()) {
            return false;
        } else if (order().kind.lasts()) {
            done();
        } else {
            fail("it took too long");
        }
        return true;
    }

    private void finish() {
        Order order = order();
        boolean isEmptyHanded = order.kind == Order.Kind.HUNT && !animal.hunt()
            .isCarrying();
        if (order.kind.lasts()) {
            acts.addAll(plans.make(order));
        } else if (isEmptyHanded) {
            fail(whyNot());
        } else {
            done();
        }
    }

    private String whyNot() {
        return switch (order().kind) {
            case FLEE -> "it found no way out";
            case LEAP -> OrderPlans.NO_LANDING;
            case HUNT, FOLLOW -> "the other one got away";
            default -> "it found no way to get there";
        };
    }

    private void done() {
        mission.done();
        stop();
    }

    private void fail(String why) {
        mission.fail(why);
        stop();
    }
}
