package com.snellefiets.daywaterflows.wading;

import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.IRuleWorld;

/** How fast someone moves who stands in shallow liquid: the less of it, the closer to the speed on land. */
public final class WadingRule {

    /** What is left of the motion after one tick, with the numbers of Minecraft. */
    public static final float WATER_FRICTION = 0.8F;
    static final float GROUND_FRICTION = 0.546F;
    static final float AIR_FRICTION = 0.91F;

    private WadingRule() {}

    /**
     * Jumping needs ground. Whoever floats in shallow liquid above deep liquid has to swim on, or never gets out.
     *
     * @param steps      of the fullest block the body touches, 0 means that there is no liquid at all
     * @param stepsBelow the same one block further down
     */
    static boolean isWading(int steps, int stepsBelow, boolean onGround) {
        return isShallow(steps) && (onGround || !FlowingLiquid.isMoreThanHalf(stepsBelow));
    }

    private static boolean isShallow(int steps) {
        return steps > 0 && !FlowingLiquid.isMoreThanHalf(steps);
    }

    /** Whoever gets the same push every tick ends up at this speed. */
    static float topSpeed(float acceleration, float friction) {
        return acceleration / (1 - friction);
    }

    static float acceleration(float topSpeed, float friction) {
        return topSpeed * (1 - friction);
    }

    /** Each step takes an eighth of what a full block slows down. Nobody gets slower than in a full block. */
    static float speed(int steps, float onLand, float inWater) {
        float slowedDown = onLand - (onLand - inWater) * steps / IRuleWorld.FULL;
        return Math.max(slowedDown, inWater);
    }
}
