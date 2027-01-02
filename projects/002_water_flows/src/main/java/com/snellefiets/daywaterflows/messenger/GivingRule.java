package com.snellefiets.daywaterflows.messenger;

import com.snellefiets.daywaterflows.flow.FlowRules;
import com.snellefiets.daywaterflows.flow.Surface;

/** From which difference on a full block gives something to a low one. */
final class GivingRule {

    private final FlowRules flowRules;
    private final int minDifference;

    GivingRule(FlowRules flowRules, int minDifference) {
        this.flowRules = flowRules;
        this.minDifference = minDifference;
    }

    /** An empty block and a wall never get anything. */
    boolean isEnough(int low, int full) {
        return low > 0 && full - low >= minDifference;
    }

    /** @return {@code true} if 1 step has moved */
    boolean give(Surface surface, RingWalk full, RingWalk low) {
        return flowRules.move(surface.world, full.x(), surface.y, full.z(), low.x(), surface.y, low.z(), 1);
    }
}
