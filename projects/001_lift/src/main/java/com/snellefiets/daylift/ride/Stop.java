package com.snellefiets.daylift.ride;

import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.StopPoint;

/** The platform at a stop point. On the floor the cart can face any direction, on the wall only away from it. */
public final class Stop {

    public final StopPoint point;
    /** Where the cart is facing. The claws are at the back. */
    public final ForgeDirection cartFacing;

    public Stop(StopPoint point, ForgeDirection cartFacing) {
        this.point = point;
        this.cartFacing = point.inFloor() ? cartFacing : point.face;
    }

    /** The platform when it has moved from here to there. It takes its direction along onto the floor. */
    Stop movedTo(StopPoint next) {
        return new Stop(next, cartFacing);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Stop stop && stop.cartFacing == cartFacing && stop.point.equals(point);
    }

    @Override
    public int hashCode() {
        return point.hashCode() * 7 + cartFacing.ordinal();
    }

    @Override
    public String toString() {
        return point + " " + cartFacing;
    }
}
