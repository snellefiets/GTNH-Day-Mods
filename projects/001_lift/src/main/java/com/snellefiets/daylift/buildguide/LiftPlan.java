package com.snellefiets.daylift.buildguide;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.BlockPos;

/** Which block of a lift goes where, in the order they are built. Works without a world. */
final class LiftPlan {

    enum Part {
        BUTTON,
        RAIL,
        POWER_UNIT,
        /** Nothing may be in the way here. */
        FREE
    }

    static final class Spot {

        final Part part;
        final BlockPos pos;

        Spot(Part part, BlockPos pos) {
            this.part = part;
            this.pos = pos;
        }
    }

    private LiftPlan() {}

    /** From the button upwards, with a lane that is one block higher. */
    static List<Spot> column(BlockPos button, ForgeDirection front, int rails) {
        List<Spot> spots = new ArrayList<>();
        BlockPos pos = button;
        for (int i = 0; i < rails; i++) {
            spots.add(new Spot(Part.FREE, pos.plus(front)));
            spots.add(new Spot(i == 0 ? Part.BUTTON : Part.RAIL, pos));
            pos = pos.plus(ForgeDirection.UP);
        }
        spots.add(new Spot(Part.FREE, pos.plus(front)));
        return spots;
    }

    /** Behind the button. Placed by the projector, it has its vent on top. */
    static List<Spot> powerUnit(BlockPos button, ForgeDirection front) {
        BlockPos behind = button.plus(front.getOpposite());
        return Arrays.asList(new Spot(Part.FREE, behind.plus(ForgeDirection.UP)), new Spot(Part.POWER_UNIT, behind));
    }
}
