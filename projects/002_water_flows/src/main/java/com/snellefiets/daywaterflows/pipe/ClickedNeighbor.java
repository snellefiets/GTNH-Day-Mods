package com.snellefiets.daywaterflows.pipe;

import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidTankInfo;

/** What a pipe end is placed against. That decides where its opening points. */
enum ClickedNeighbor {

    /** Also another pipe end. */
    PIPE,
    TANK,
    /** A wall, a cable or a machine without a tank. */
    OTHER;

    /** @param tanks what the device says about the clicked side, may be {@code null} */
    static boolean holdsFluid(FluidTankInfo[] tanks) {
        if (tanks == null) {
            return false;
        }
        for (FluidTankInfo tank : tanks) {
            if (tank != null && tank.capacity > 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * @param clickedSide   the side on which this neighbor lies
     * @param towardsPlayer as with the dispenser
     */
    int opening(int clickedSide, int towardsPlayer) {
        return switch (this) {
            case PIPE -> ForgeDirection.OPPOSITES[clickedSide];
            case TANK -> clickedSide;
            case OTHER -> towardsPlayer;
        };
    }
}
