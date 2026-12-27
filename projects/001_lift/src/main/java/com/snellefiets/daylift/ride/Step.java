package com.snellefiets.daylift.ride;

import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.RailMeta;
import com.snellefiets.daylift.track.StopPoint;

/**
 * The way from one stop point to the next. What kind it is follows from the two: straight, around the outside of an
 * edge or inside in a corner. Only calculation, without a world.
 */
public final class Step {

    /** The ride over an edge between wall and floor is this many blocks long: one up and one across. */
    static final int EDGE = 2;
    private static final float QUARTER = 90.0F;
    /** At the wall corner the first and the last quarter of the time go straight. */
    private static final double STRAIGHT = 0.25;
    private static final double HALF = 0.5;

    private Step() {}

    public static boolean isOuter(StopPoint a, StopPoint b) {
        return a.rail.equals(b.rail);
    }

    /** In an inner corner both stop points are the same block, only in front of another rail. */
    static boolean isInner(StopPoint a, StopPoint b) {
        return a.face != b.face && !isOuter(a, b);
    }

    /** At the foot of a wall there are two stops at the same place. If the cart need not turn either, nothing moves. */
    static boolean isSameSpot(Stop a, Stop b) {
        return isInner(a.point, b.point) && a.cartFacing == b.cartFacing;
    }

    /** Does it lead from one wall to the next wall? Then the rider always turns along. */
    static boolean isWallCorner(StopPoint a, StopPoint b) {
        return a.face != b.face && !a.inFloor() && !b.inFloor();
    }

    /** In which direction one has to leave a to get to b. */
    public static ForgeDirection direction(StopPoint a, StopPoint b) {
        if (isOuter(a, b)) return b.face;
        if (isInner(a, b)) return b.face.getOpposite();
        for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
            BlockPos neighborPos = a.rail.plus(direction);
            if (neighborPos.equals(b.rail)) return direction;
        }
        return ForgeDirection.UNKNOWN;
    }

    /** In which direction it goes straight on in b when coming from a. */
    static ForgeDirection arrival(StopPoint a, StopPoint b) {
        if (isOuter(a, b)) return a.face.getOpposite();
        return isInner(a, b) ? a.face : direction(a, b);
    }

    /** The stop point that a step of this kind leads to. Reverses the questions above, for the packet to the client. */
    static StopPoint target(StopPoint from, ForgeDirection direction, boolean outer, boolean inner) {
        if (outer) return new StopPoint(from.rail, direction);
        BlockPos neighborPos = from.rail.plus(direction);
        return inner ? new StopPoint(neighborPos.plus(from.face), direction.getOpposite())
            : new StopPoint(neighborPos, from.face);
    }

    /**
     * @param cornerLength a quarter turn is this long on the route, so at normal speed it always takes the same time
     */
    static double length(Stop a, Stop b, double cornerLength) {
        if (isWallCorner(a.point, b.point)) return cornerLength;
        double turning = a.cartFacing == b.cartFacing ? 0 : cornerLength;
        if (isInner(a.point, b.point)) return turning;
        return isOuter(a.point, b.point) ? EDGE + turning : 1;
    }

    /** It counts as this many blocks when snapping. */
    static int blocks(Stop a, Stop b) {
        if (isInner(a.point, b.point)) return 0;
        return isOuter(a.point, b.point) ? EDGE : 1;
    }

    static float yaw(ForgeDirection cartFacing) {
        return RailMeta.of(cartFacing) * QUARTER;
    }

    /** The cart turns by this much from a to b, the short way. */
    static float rotation(Stop a, Stop b) {
        return MathHelper.wrapAngleTo180_float(yaw(b.cartFacing) - yaw(a.cartFacing));
    }

    static Pose pose(Stop stop) {
        return around(stop.point.inFront(), 0, 0, 0, yaw(stop.cartFacing), !stop.point.inFloor());
    }

    /** @param covered it is already this far along on this step, out of length in total */
    static Pose pose(Stop a, Stop b, double covered, double length) {
        double fraction = covered / length;
        if (isInner(a.point, b.point)) {
            boolean onWall = !(fraction < HALF ? a : b).point.inFloor();
            return around(a.point.inFront(), 0, 0, 0, turnedYaw(a, b, fraction), onWall);
        }
        if (!isOuter(a.point, b.point)) {
            ForgeDirection direction = direction(a.point, b.point);
            return around(
                a.point.inFront(),
                direction.offsetX * fraction,
                direction.offsetY * fraction,
                direction.offsetZ * fraction,
                yaw(a.cartFacing),
                !a.point.inFloor());
        }
        if (isWallCorner(a.point, b.point)) return wallCorner(a, b, fraction);
        return a.point.inFloor() ? edge(b, a, length - covered, length) : edge(a, b, covered, length);
    }

    /** Around the edge between two walls: up to the edge, a quarter circle, away from it again. */
    private static Pose wallCorner(Stop a, Stop b, double fraction) {
        ForgeDirection from = a.point.face;
        ForgeDirection to = b.point.face;
        double frontA;
        double frontB;
        double angle = 0;
        if (fraction < STRAIGHT) {
            frontA = 1;
            frontB = HALF * fraction / STRAIGHT;
        } else if (fraction > 1 - STRAIGHT) {
            angle = 1;
            frontA = HALF * (1 - fraction) / STRAIGHT;
            frontB = 1;
        } else {
            angle = (fraction - STRAIGHT) / (1 - 2 * STRAIGHT);
            // The edge itself is half a block away from the center of the rail, in both directions
            frontA = HALF + HALF * Math.cos(angle * Math.PI / 2);
            frontB = HALF + HALF * Math.sin(angle * Math.PI / 2);
        }
        return around(
            a.point.rail,
            from.offsetX * frontA + to.offsetX * frontB,
            0,
            from.offsetZ * frontA + to.offsetZ * frontB,
            turnedYaw(a, b, angle),
            !a.point.inFloor());
    }

    /** From the wall to the floor: up until above the edge, horizontally over it, there maybe still turn. */
    private static Pose edge(Stop wall, Stop floor, double covered, double length) {
        ForgeDirection front = wall.point.face;
        double up = Math.min(covered, 1);
        double inwards = Math.min(Math.max(covered - 1, 0), 1);
        double turned = covered > EDGE ? (covered - EDGE) / (length - EDGE) : 0;
        return around(
            wall.point.inFront(),
            -front.offsetX * inwards,
            up,
            -front.offsetZ * inwards,
            turnedYaw(wall, floor, turned),
            inwards == 0);
    }

    private static float turnedYaw(Stop a, Stop b, double fraction) {
        return yaw(a.cartFacing) + (float) (rotation(a, b) * fraction);
    }

    private static Pose around(BlockPos pos, double x, double y, double z, float yaw, boolean onWall) {
        return new Pose(pos.x + HALF + x, pos.y + y, pos.z + HALF + z, yaw, onWall);
    }
}
