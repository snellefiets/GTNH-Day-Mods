package com.snellefiets.daywaterflows.messenger;

import com.snellefiets.daywaterflows.config.ControlTickerConfig;
import com.snellefiets.daywaterflows.config.MessengerConfig;
import com.snellefiets.daywaterflows.flow.FlowRules;

/** What a messenger is told before it sets off. */
final class Orders {

    final Strategy strategy;
    final int distance;
    final int rings;
    final GivingRule rule;

    Orders(Strategy strategy, int distance, int rings, GivingRule rule) {
        this.strategy = strategy;
        this.distance = distance;
        this.rings = rings;
        this.rule = rule;
    }

    /** As it is set right now. */
    static Orders current(FlowRules flowRules) {
        return new Orders(
            MessengerConfig.strategy,
            MessengerConfig.distance,
            MessengerConfig.rings,
            new GivingRule(flowRules, ControlTickerConfig.minDifference));
    }
}
