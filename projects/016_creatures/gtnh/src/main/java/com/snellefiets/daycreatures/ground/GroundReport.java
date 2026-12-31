package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.order.Doing;
import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daylib.api.control.Sight;

/** Tells whoever watches an animal what is going on in its mind. */
final class GroundReport {

    private GroundReport() {}

    static String doing(GroundMind mind) {
        Order order = mind.steering()
            .order();
        if (order != null) return order.kind.doing;
        return mind.goal() == Goal.FLEE && !mind.isRunningAway() ? Doing.RECOVERS : Doing.of(mind.goal());
    }

    static void describe(GroundMind mind, Sight sight) {
        Order order = mind.steering()
            .order();
        if (order != null) sight.with("order", order.kind.command());
        double[] target = mind.target();
        if (target != null) sight.with("target", new long[] { Math.round(target[0]), Math.round(target[1]) });
    }
}
