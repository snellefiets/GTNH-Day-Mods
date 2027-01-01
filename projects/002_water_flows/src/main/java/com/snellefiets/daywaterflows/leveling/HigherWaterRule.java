package com.snellefiets.daywaterflows.leveling;

import com.snellefiets.daywaterflows.flow.FlowRules;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.Sides;
import com.snellefiets.daywaterflows.flow.Surface;

/**
 * In a long ditch every block is only 1 step lower than the one before, so nothing flows, and a look in a random
 * direction nearly always ends at the wall. Here the neighbor with a little more shows the way: the block follows the
 * water until it gets clearly higher and fetches one step from there. Does not know Minecraft, only
 * {@link IRuleWorld}.
 */
public final class HigherWaterRule {

    private static final int NONE = -1;

    private final FlowRules flowRules;
    private final int range;
    private final int minDifference;

    /** @param range this many blocks far, 0 = not at all */
    public HigherWaterRule(FlowRules flowRules, int range, int minDifference) {
        this.flowRules = flowRules;
        this.range = range;
        this.minDifference = minDifference;
    }

    /**
     * Goes from this block across the surface, straight on, and turns only where there is no other way.
     *
     * @return {@code true} if a step has moved
     */
    public boolean fetch(IRuleWorld world, int x, int y, int z) {
        Surface surface = new Surface(world, y);
        int here = surface.level(x, z);
        if (here <= 0 || here + minDifference > IRuleWorld.FULL) {
            return false;
        }
        int side = higherSide(surface, x, z, here);
        int thereX = x;
        int thereZ = z;
        for (int distance = 0; distance < range && side != NONE; distance++) {
            thereX += Sides.DX[side];
            thereZ += Sides.DZ[side];
            int there = surface.level(thereX, thereZ);
            if (there < here) {
                return false;
            }
            if (there - here >= minDifference) {
                return flowRules.move(world, thereX, y, thereZ, x, y, z, 1);
            }
            side = onwards(surface, thereX, thereZ, side);
        }
        return false;
    }

    /** Where the water is higher, by chance if there are several. */
    private static int higherSide(Surface surface, int x, int z, int here) {
        int choice = NONE;
        int ties = 0;
        for (int side = 0; side < Sides.COUNT; side++) {
            if (surface.isWetBeside(x, z, side) && surface.level(x + Sides.DX[side], z + Sides.DZ[side]) > here) {
                ties++;
                choice = surface.world.random(ties) == 0 ? side : choice;
            }
        }
        return choice;
    }

    private static int onwards(Surface surface, int x, int z, int side) {
        if (surface.isWetBeside(x, z, side)) {
            return side;
        }
        int turn = Sides.across(side, surface.world.random(2));
        if (surface.isWetBeside(x, z, turn)) {
            return turn;
        }
        int otherTurn = Sides.opposite(turn);
        return surface.isWetBeside(x, z, otherTurn) ? otherTurn : NONE;
    }
}
