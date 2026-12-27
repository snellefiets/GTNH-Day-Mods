package com.snellefiets.daylift.ride;

/**
 * Where the platform is at a position of the route and where it is facing. x and z are the center, y is the underside.
 */
public final class Pose {

    public final double x;
    public final double y;
    public final double z;
    /** Where the cart is facing, in degrees like the view of a player. */
    public final float yaw;
    /** Does it hang on the wall? Then the claws grip the rail. */
    public final boolean onWall;

    Pose(double x, double y, double z, float yaw, boolean onWall) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.onWall = onWall;
    }
}
