package com.snellefiets.daywaterflows.wading;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class WadingRuleTest {

    private static final float ON_LAND = 4;
    private static final float IN_WATER = 2;
    private static final float TOLERANCE = 0.0001F;

    @Test
    void upToHalfFullIsShallow() {
        for (int steps = 1; steps <= FULL; steps++) {
            assertEquals(steps <= 4, WadingRule.isShallow(steps), steps + "/8");
        }
    }

    @Test
    void withoutLiquidNobodyWades() {
        assertFalse(WadingRule.isShallow(0));
    }

    @Test
    void eachStepSlowsDownByOneEighth() {
        for (int steps = 0; steps <= FULL; steps++) {
            assertEquals(ON_LAND - steps * 0.25F, WadingRule.speed(steps, ON_LAND, IN_WATER), TOLERANCE, steps + "/8");
        }
    }

    @Test
    void whoIsFasterInWaterStaysThatFast() {
        for (int steps = 1; steps <= FULL; steps++) {
            assertEquals(ON_LAND, WadingRule.speed(steps, IN_WATER, ON_LAND), TOLERANCE, steps + "/8");
        }
    }

    @Test
    void theSamePushEveryTickReachesTheTopSpeed() {
        float push = WadingRule.acceleration(ON_LAND, WadingRule.WATER_FRICTION);
        float speed = 0;
        for (int tick = 0; tick < 100; tick++) {
            speed = speed * WadingRule.WATER_FRICTION + push;
        }
        assertEquals(ON_LAND, speed, TOLERANCE);
        assertEquals(ON_LAND, WadingRule.topSpeed(push, WadingRule.WATER_FRICTION), TOLERANCE);
    }
}
