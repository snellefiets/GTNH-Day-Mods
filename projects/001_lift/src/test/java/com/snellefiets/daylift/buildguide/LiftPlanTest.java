package com.snellefiets.daylift.buildguide;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylift.track.BlockPos;

/** What the hologram projector builds, block by block. */
class LiftPlanTest {

    private static final BlockPos BUTTON = new BlockPos(10, 64, -3);

    private static List<String> text(List<LiftPlan.Spot> spots) {
        List<String> lines = new ArrayList<>();
        for (LiftPlan.Spot spot : spots) lines.add(spot.part + " " + spot.pos);
        return lines;
    }

    /** Before each rail it looks whether the lane in front of it is free. */
    @Test
    void columnFromBottomToTop() {
        assertEquals(
            Arrays.asList(
                "FREE 10 64 -2",
                "BUTTON 10 64 -3",
                "FREE 10 65 -2",
                "RAIL 10 65 -3",
                "FREE 10 66 -2",
                "RAIL 10 66 -3",
                "FREE 10 67 -2"),
            text(LiftPlan.column(BUTTON, ForgeDirection.SOUTH, 3)));
    }

    @Test
    void powerUnitBehindTheButton() {
        assertEquals(
            Arrays.asList("FREE 9 65 -3", "POWER_UNIT 9 64 -3"),
            text(LiftPlan.powerUnit(BUTTON, ForgeDirection.EAST)));
    }
}
