package com.snellefiets.daywaterflows.pipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraftforge.fluids.FluidTankInfo;

import org.junit.jupiter.api.Test;

class ClickedNeighborTest {

    private static final int DOWN = 0;
    private static final int UP = 1;
    private static final int WEST = 4;
    private static final int EAST = 5;

    @Test
    void pointsAwayFromAPipeAndTowardsATank() {
        assertEquals(EAST, ClickedNeighbor.PIPE.opening(WEST, UP));
        assertEquals(DOWN, ClickedNeighbor.PIPE.opening(UP, WEST));
        assertEquals(WEST, ClickedNeighbor.TANK.opening(WEST, UP));
    }

    @Test
    void otherwisePointsTowardsThePlayer() {
        assertEquals(UP, ClickedNeighbor.OTHER.opening(WEST, UP));
    }

    /** Every machine and every cable of GregTech could hold fluid by its class. Most of them have no tank. */
    @Test
    void onlyATankWithRoomHoldsFluid() {
        FluidTankInfo without = new FluidTankInfo(null, 0);
        FluidTankInfo with = new FluidTankInfo(null, 16000);
        assertFalse(ClickedNeighbor.holdsFluid(null));
        assertFalse(ClickedNeighbor.holdsFluid(new FluidTankInfo[0]));
        assertFalse(ClickedNeighbor.holdsFluid(new FluidTankInfo[] { null, without }));
        assertTrue(ClickedNeighbor.holdsFluid(new FluidTankInfo[] { null, without, with }));
    }
}
