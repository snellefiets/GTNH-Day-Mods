package com.snellefiets.daywaterflows.leveling;

import com.snellefiets.daywaterflows.flow.FlowRules;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.Sides;

/**
 * Sideways it only flows from 2 steps of difference on, a large lake would remain as a slope. So every now and then a
 * block at the surface gives one step to the first lower one in a random direction, even if that one is far away. Does
 * not know Minecraft, only {@link IRuleWorld}.
 */
public final class LevelingRule {

    private final FlowRules flowRules;
    private final int range;
    private final int minDifference;

    public LevelingRule(FlowRules flowRules, int range, int minDifference) {
        this.flowRules = flowRules;
        this.range = range;
        this.minDifference = minDifference;
    }

    /**
     * Goes from this block across the surface, straight or in a zigzag.
     *
     * @return {@code true} if a step has moved
     */
    public boolean levelOut(IRuleWorld world, int x, int y, int z) {
        int here = world.level(x, y, z);
        if (here <= minDifference) {
            // The other block must still be wet too
            return false;
        }
        int one = world.random(Sides.COUNT);
        int other = world.random(2) == 0 ? one : across(one, world.random(2));
        int thereX = x;
        int thereZ = z;
        for (int distance = 0; distance < range; distance++) {
            int side = distance % 2 == 0 ? one : other;
            thereX += Sides.DX[side];
            thereZ += Sides.DZ[side];
            int there = world.level(thereX, y, thereZ);
            if (there <= 0 || there > here || world.level(thereX, y + 1, thereZ) > 0) {
                return false;
            }
            if (here - there >= minDifference) {
                return flowRules.move(world, x, y, z, thereX, y, thereZ, 1);
            }
        }
        return false;
    }

    /** West and east lie across north and south. */
    private static int across(int side, int which) {
        return (side < 2 ? 2 : 0) + which;
    }
}
