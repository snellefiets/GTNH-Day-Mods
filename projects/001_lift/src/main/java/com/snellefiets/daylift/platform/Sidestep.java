package com.snellefiets.daylift.platform;

import java.util.Arrays;
import java.util.List;

import net.minecraft.util.AxisAlignedBB;

import com.snellefiets.daylift.ride.Pose;

/** The way out of the lane for somebody who stands in it, crosswise to the ride. Works without a world. */
final class Sidestep {

    /** Whoever only reaches this far over the edge of the lane is not in the way. */
    static final double MARGIN = 0.25;
    private static final double HALF_BLOCK = 0.5;

    /** They have to move this far. */
    final double x;
    final double z;

    private Sidestep(double x, double z) {
        this.x = x;
        this.z = z;
    }

    /**
     * To both sides, first to the one where less distance is missing.
     *
     * @param box of the one who stands there
     */
    static List<Sidestep> shortestFirst(Pose from, Pose to, AxisAlignedBB box) {
        boolean alongX = Math.abs(to.x - from.x) > Math.abs(to.z - from.z);
        double middle = alongX ? (box.minZ + box.maxZ) / 2 : (box.minX + box.maxX) / 2;
        double beside = middle - (alongX ? to.z : to.x);
        double width = alongX ? box.maxZ - box.minZ : box.maxX - box.minX;
        double clear = HALF_BLOCK - MARGIN + width / 2;
        double nearer = (beside >= 0 ? clear : -clear) - beside;
        double farther = (beside >= 0 ? -clear : clear) - beside;
        return alongX ? Arrays.asList(new Sidestep(0, nearer), new Sidestep(0, farther))
            : Arrays.asList(new Sidestep(nearer, 0), new Sidestep(farther, 0));
    }
}
