package com.snellefiets.daylift.ride;

import static com.snellefiets.daylift.track.TrackKit.stopPoint;
import static net.minecraftforge.common.util.ForgeDirection.DOWN;
import static net.minecraftforge.common.util.ForgeDirection.EAST;
import static net.minecraftforge.common.util.ForgeDirection.NORTH;
import static net.minecraftforge.common.util.ForgeDirection.SOUTH;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static net.minecraftforge.common.util.ForgeDirection.WEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylift.track.StopPoint;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/** Lengths, places and turns on the route and where it stops after releasing. */
class RouteTest {

    private static final double SPEED = RideRules.perTick(8.6);
    /** 0.4 seconds of riding. */
    private static final double CORNER = 8.6 * 0.4;
    private static final double SNAP = 2.0;
    private static final int UPWARDS = 1;
    private static final int DOWNWARDS = -1;

    // region Where it stops, as before on the column

    /** A column from bottom to top, there position and height are the same. */
    private static Route column(int top, Integer... buttonsAt) {
        Set<Integer> buttons = new HashSet<>(Arrays.asList(buttonsAt));
        List<Stop> stops = new ArrayList<>();
        for (int y = 1; y <= top; y++) stops.add(new Stop(stopPoint(0, y, 0, SOUTH), SOUTH));
        return Route.standing(new Stop(stopPoint(0, 0, 0, SOUTH), SOUTH), CORNER)
            .changed(new Route.Change(0, UPWARDS, 0), stops, CORNER, stopPoint -> buttons.contains(stopPoint.rail.y));
    }

    @Test
    void wholeColumnIn147Ticks() {
        Route route = column(63);
        assertEquals(63, route.end(UPWARDS));
        assertEquals(147, RideRules.ticks(route.end(UPWARDS) - route.end(DOWNWARDS), SPEED));
    }

    @Test
    void snapsBeforeAndAfter() {
        Route route = column(60, 0, 20, 40);
        assertEquals(20, route.stopAfterRelease(18.5, 0, UPWARDS, SNAP));
        assertEquals(20, route.stopAfterRelease(21, 0, UPWARDS, SNAP));
        assertEquals(20, route.stopAfterRelease(21.5, 40, DOWNWARDS, SNAP));
        assertEquals(20, route.stopAfterRelease(19, 40, DOWNWARDS, SNAP));
    }

    @Test
    void snapsToTheCloserOne() {
        Route route = column(60, 20, 23);
        assertEquals(20, route.stopAfterRelease(21.2, 0, UPWARDS, SNAP));
        assertEquals(23, route.stopAfterRelease(21.8, 0, UPWARDS, SNAP));
    }

    @Test
    void stopsAtTheNextBlock() {
        Route route = column(60, 0, 20, 40);
        assertEquals(16, route.stopAfterRelease(16, 0, UPWARDS, SNAP));
        assertEquals(17, route.stopAfterRelease(16.2, 0, UPWARDS, SNAP));
        assertEquals(23, route.stopAfterRelease(23.9, 40, DOWNWARDS, SNAP));
        assertEquals(17, column(60).stopAfterRelease(16.2, 0, UPWARDS, SNAP));
    }

    /** The button where one sets off does not pull back. */
    @Test
    void aTapIsOneBlock() {
        Route route = column(60, 0, 20, 40);
        for (double position : new double[] { 20, 20.1, 20.43, 20.86, 21 }) {
            assertEquals(21, route.stopAfterRelease(position, 20, UPWARDS, SNAP));
        }
        for (double position : new double[] { 20, 19.9, 19.57, 19 }) {
            assertEquals(19, route.stopAfterRelease(position, 20, DOWNWARDS, SNAP));
        }
        // Set off in the middle of a block, for example while sinking
        assertEquals(11, route.stopAfterRelease(10.3, 10.3, UPWARDS, SNAP));
        assertEquals(10, route.stopAfterRelease(10.3, 10.3, DOWNWARDS, SNAP));
    }

    @Test
    void foremostStop() {
        Route route = column(20);
        assertEquals(10, route.foremost(10, UPWARDS));
        assertEquals(11, route.foremost(10.43, UPWARDS));
        assertEquals(10, route.foremost(10, DOWNWARDS));
        assertEquals(9, route.foremost(9.57, DOWNWARDS));
        // Leftovers from adding up do not count as a new block
        assertEquals(10, route.foremost(10.0000000001, UPWARDS));
        assertEquals(10, route.foremost(9.9999999999, DOWNWARDS));
    }

    // endregion
    // region Corners

    private static Route route(ForgeDirection cartFacing, StopPoint... points) {
        Stop first = new Stop(points[0], cartFacing);
        List<Stop> after = new ArrayList<>();
        Stop previous = first;
        for (int i = 1; i < points.length; i++) {
            previous = previous.movedTo(points[i]);
            after.add(previous);
        }
        return Route.standing(first, CORNER)
            .changed(new Route.Change(0, UPWARDS, 0), after, CORNER, stopPoint -> false);
    }

    private static void assertPose(Pose pose, double x, double y, double z, double yaw) {
        assertEquals(x, pose.x, 1.0E-6);
        assertEquals(y, pose.y, 1.0E-6);
        assertEquals(z, pose.z, 1.0E-6);
        assertEquals(0, MathHelper.wrapAngleTo180_double(yaw - pose.yaw), 0.001);
    }

    /**
     * From the wall onto the roof: first up until above the edge, then horizontally, without turning and at full speed.
     */
    @Test
    void edgeOntoTheRoof() {
        Route route = route(
            SOUTH,
            stopPoint(0, 2, 0, SOUTH),
            stopPoint(0, 3, 0, SOUTH),
            stopPoint(0, 3, 0, UP),
            stopPoint(0, 3, -1, UP));
        assertEquals(4, route.end(UPWARDS));
        assertPose(route.pose(0), 0.5, 2, 1.5, 0);
        assertPose(route.pose(1), 0.5, 3, 1.5, 0);
        assertPose(route.pose(1.5), 0.5, 3.5, 1.5, 0);
        assertPose(route.pose(2), 0.5, 4, 1.5, 0);
        assertPose(route.pose(2.5), 0.5, 4, 1, 0);
        assertPose(route.pose(3), 0.5, 4, 0.5, 0);
        assertPose(route.pose(4), 0.5, 4, -0.5, 0);
        assertTrue(route.pose(1.9).onWall);
        assertFalse(route.pose(2.1).onWall);
    }

    /** Back from the roof, but the cart is facing elsewhere: first it turns, then it goes over the edge. */
    @Test
    void fromTheRoofWithTurning() {
        Route route = route(WEST, stopPoint(0, 3, -1, UP), stopPoint(0, 3, 0, UP), stopPoint(0, 3, 0, SOUTH));
        assertEquals(1 + CORNER + 2, route.end(UPWARDS), 1.0E-6);
        assertPose(route.pose(1), 0.5, 4, 0.5, 90);
        assertPose(route.pose(1 + CORNER / 2), 0.5, 4, 0.5, 45);
        assertPose(route.pose(1 + CORNER), 0.5, 4, 0.5, 0);
        assertPose(route.pose(1 + CORNER + 1), 0.5, 4, 1.5, 0);
        assertPose(route.pose(1 + CORNER + 2), 0.5, 3, 1.5, 0);
    }

    @Test
    void outerWallCorner() {
        Route route = route(SOUTH, stopPoint(0, 0, 0, SOUTH), stopPoint(0, 0, 0, EAST));
        assertEquals(CORNER, route.end(UPWARDS), 1.0E-6);
        assertPose(route.pose(0), 0.5, 0, 1.5, 0);
        assertPose(route.pose(CORNER / 4), 1, 0, 1.5, 0);
        // In the middle of the quarter circle around the edge at x=1, z=1
        assertPose(route.pose(CORNER / 2), 1 + Math.sqrt(0.125), 0, 1 + Math.sqrt(0.125), -45);
        assertPose(route.pose(CORNER * 3 / 4), 1.5, 0, 1, -90);
        assertPose(route.pose(CORNER), 1.5, 0, 0.5, -90);
    }

    @Test
    void innerWallCornerTurnsOnTheSpot() {
        // Both rails are in front of the same block 1, 0, 1
        Route route = route(SOUTH, stopPoint(1, 0, 0, SOUTH), stopPoint(0, 0, 1, EAST));
        assertEquals(CORNER, route.end(UPWARDS), 1.0E-6);
        assertPose(route.pose(0), 1.5, 0, 1.5, 0);
        assertPose(route.pose(CORNER / 2), 1.5, 0, 1.5, -45);
        assertPose(route.pose(CORNER), 1.5, 0, 1.5, -90);
    }

    /** At the foot of a wall, floor and wall are the same block. */
    @Test
    void footOfTheWall() {
        StopPoint[] points = { stopPoint(0, 0, 2, UP), stopPoint(0, 0, 1, UP), stopPoint(0, 1, 0, SOUTH),
            stopPoint(0, 2, 0, SOUTH) };
        Route route = route(SOUTH, points);
        assertEquals(2, route.end(UPWARDS), 1.0E-6);
        assertPose(route.pose(1), 0.5, 1, 1.5, 0);
        assertTrue(route.pose(1).onWall);
        assertPose(route.pose(2), 0.5, 2, 1.5, 0);
        // The cart faces the wall: it turns around first
        route = route(NORTH, points);
        assertEquals(2 + CORNER, route.end(UPWARDS), 1.0E-6);
        assertEquals(90, Math.abs(MathHelper.wrapAngleTo180_float(route.pose(1 + CORNER / 2).yaw)), 0.001);
    }

    /** It can never stop in a corner, and snapping counts in blocks. */
    @Test
    void releaseInTheCorner() {
        Route route = route(
            SOUTH,
            stopPoint(-1, 0, 0, SOUTH),
            stopPoint(0, 0, 0, SOUTH),
            stopPoint(0, 0, 0, EAST),
            stopPoint(0, 0, -1, EAST));
        assertEquals(1 + CORNER, route.stopAfterRelease(1.5, 0, UPWARDS, SNAP), 1.0E-6);
        assertEquals(1, route.stopAfterRelease(1.5, route.end(UPWARDS), DOWNWARDS, SNAP), 1.0E-6);
        // A button behind the corner is 2 blocks away, that is just enough
        StopPoint button = stopPoint(0, 0, 0, EAST);
        List<Stop> after = new ArrayList<>();
        for (int i = 1; i < route.count(); i++) after.add(route.stop(i));
        Route withButton = route.changed(new Route.Change(0, UPWARDS, 0), after, CORNER, button::equals);
        assertEquals(1 + CORNER, withButton.stopAfterRelease(1, 0, UPWARDS, SNAP), 1.0E-6);
        assertEquals(1, withButton.stopAfterRelease(0.9, 0, UPWARDS, SNAP), 1.0E-6);
    }

    /** Once around everything: no jump, and the view turns along exactly at wall corners. */
    @Test
    void noJumpAnywhere() {
        Route route = bigRound();
        double turned = 0;
        Pose before = route.pose(0);
        double step = 0.01;
        for (double position = step; position <= route.end(UPWARDS); position += step) {
            Pose now = route.pose(position);
            double distance = Math
                .sqrt(Math.pow(now.x - before.x, 2) + Math.pow(now.y - before.y, 2) + Math.pow(now.z - before.z, 2));
            assertTrue(distance <= step * 1.01, "jump at " + position + ": " + distance);
            float rotation = MathHelper.wrapAngleTo180_float(now.yaw - before.yaw);
            assertTrue(Math.abs(rotation) < 0.6, "rotation at " + position + ": " + rotation);
            float along = route.turnAlong(position - step, position, false);
            turned += along;
            before = now;
        }
        // The two wall corners cancel each other out
        assertEquals(0, turned, 0.5);
        assertEquals(0, route.viewTurn(route.end(UPWARDS)) - route.viewTurn(0), 0.001);
    }

    /** A quarter turn to the left around the outside, to the right in the angle. */
    @Test
    void theViewTurnsAlongAtASingleWallCorner() {
        Route outer = route(
            SOUTH,
            stopPoint(-1, 0, 0, SOUTH),
            stopPoint(0, 0, 0, SOUTH),
            stopPoint(0, 0, 0, EAST),
            stopPoint(0, 0, -1, EAST));
        assertEquals(-90, wholeTurn(outer), 0.001);
        assertEquals(-90, outer.viewTurn(outer.end(UPWARDS)) - outer.viewTurn(0), 0.001);
        Route inner = route(SOUTH, stopPoint(-1, 0, 0, SOUTH), stopPoint(0, 0, 0, SOUTH), stopPoint(1, 0, 1, WEST));
        assertEquals(90, wholeTurn(inner), 0.001);
        assertEquals(90, inner.viewTurn(inner.end(UPWARDS)) - inner.viewTurn(0), 0.001);
    }

    /** Added up in ticks, the way a client turns the view. */
    private static double wholeTurn(Route route) {
        double turned = 0;
        double before = 0;
        while (before < route.end(UPWARDS)) {
            double now = RideRules.step(before, route.end(UPWARDS), SPEED);
            turned += route.turnAlong(before, now, false);
            before = now;
        }
        return turned;
    }

    /** Floor, foot of the wall, up, outer wall corner, inner wall corner, up, over the edge, roof. */
    private static Route bigRound() {
        return route(
            SOUTH,
            stopPoint(0, 0, 2, UP),
            stopPoint(0, 0, 1, UP),
            stopPoint(0, 1, 0, SOUTH),
            stopPoint(0, 2, 0, SOUTH),
            stopPoint(0, 2, 0, EAST),
            stopPoint(0, 2, -1, EAST),
            stopPoint(1, 2, -2, SOUTH),
            stopPoint(1, 3, -2, SOUTH),
            stopPoint(1, 3, -2, UP),
            stopPoint(1, 3, -3, UP));
    }

    // endregion
    // region Changing the route

    /** Whoever drives on, turns around or turns off stays at the same position. */
    @Test
    void everyPlaceKeepsItsPosition() {
        Route route = column(60);
        List<Stop> onwards = Arrays
            .asList(new Stop(stopPoint(1, 30, 0, SOUTH), SOUTH), new Stop(stopPoint(2, 30, 0, SOUTH), SOUTH));
        Route turnedOff = route.changed(new Route.Change(29.4, UPWARDS, 30), onwards, CORNER, stopPoint -> false);
        assertEquals(32, turnedOff.end(UPWARDS));
        for (double position : new double[] { 20, 25.5, 29.4, 30 }) {
            assertEquals(route.pose(position).y, turnedOff.pose(position).y, 1.0E-9);
        }
        assertPose(turnedOff.pose(31), 1.5, 30, 1.5, 0);
        // Backwards it goes to smaller numbers, also below zero
        Stop bottom = turnedOff.stop(turnedOff.front(20));
        Route back = turnedOff.changed(
            new Route.Change(20, DOWNWARDS, turnedOff.front(20)),
            Arrays.asList(bottom.movedTo(stopPoint(0, 19, 0, SOUTH))),
            CORNER,
            stopPoint -> true);
        assertEquals(19, back.end(DOWNWARDS));
        assertPose(back.pose(19.5), 0.5, 19.5, 1.5, 0);
        assertPose(back.pose(25), 0.5, 25, 1.5, 0);
    }

    @Test
    void packetToTheClient() {
        for (ForgeDirection cartFacing : new ForgeDirection[] { SOUTH, WEST, NORTH, EAST }) {
            Route route = route(
                cartFacing,
                stopPoint(-5, 70, 2, UP),
                stopPoint(-5, 70, 1, UP),
                stopPoint(-5, 71, 0, SOUTH),
                stopPoint(-5, 72, 0, SOUTH));
            compare(route, copy(route));
        }
        compare(bigRound(), copy(bigRound()));
        Route column = column(30, 0, 7, 20);
        compare(column, copy(column));
        assertEquals(20, copy(column).stopAfterRelease(21, 0, UPWARDS, SNAP));
    }

    private static Route copy(Route route) {
        ByteBuf data = Unpooled.buffer();
        RouteData.write(route, data);
        Route copy = RouteData.read(data);
        assertEquals(0, data.readableBytes());
        return copy;
    }

    private static void compare(Route route, Route copy) {
        assertEquals(route.count(), copy.count());
        for (int i = 0; i < route.count(); i++) {
            assertEquals(route.stop(i), copy.stop(i));
            assertEquals(route.position(i), copy.position(i), 1.0E-4);
            assertEquals(route.snapsAt(i), copy.snapsAt(i));
        }
        assertEquals(route.cornerLength(), copy.cornerLength(), 1.0E-6);
    }

    // endregion

    @Test
    void downOverTheEdge() {
        Route route = route(
            SOUTH,
            stopPoint(0, 3, -1, UP),
            stopPoint(0, 3, 0, UP),
            stopPoint(0, 3, 0, SOUTH),
            stopPoint(0, 2, 0, SOUTH));
        assertEquals(4, route.end(UPWARDS), 1.0E-6);
        assertPose(route.pose(2), 0.5, 4, 1.5, 0);
        assertPose(route.pose(3), 0.5, 3, 1.5, 0);
        assertEquals(DOWN, Step.arrival(route.stop(1).point, route.stop(2).point));
        assertEquals(DOWN, Step.direction(route.stop(2).point, route.stop(3).point));
    }
}
