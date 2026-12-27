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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackKit;

/** Following the key, to a button and down without steam. */
class RouteFinderTest {

    private static final double CORNER = 8.6 * 0.4;
    private static final RouteFinder.Free FREE = (from, to) -> true;

    private static RouteFinder.Free except(StopPoint... blocked) {
        List<StopPoint> all = Arrays.asList(blocked);
        return (from, to) -> !all.contains(to);
    }

    private static StopPoint last(List<Stop> stops) {
        return stops.get(stops.size() - 1).point;
    }

    private static RouteFinder.FoundRoute to(Track track, RouteFinder.Free free, Stop from, StopPoint to) {
        return new RouteFinder(track, free)
            .to(to, Collections.singletonList(new RouteFinder.Start(from, 0, 0)), CORNER);
    }

    private static RouteFinder.FoundRoute creep(Track track, RouteFinder.Free free, Stop from) {
        return new RouteFinder(track, free).creep(Collections.singletonList(new RouteFinder.Start(from, 0, 0)), CORNER);
    }

    // region Following a key

    /** The way Snellefiets (https://github.com/snellefiets/) built it: two rails in the floor. */
    @Test
    void twoRailsInTheFloor() {
        for (ForgeDirection runDirection : new ForgeDirection[] { NORTH, SOUTH, EAST, WEST }) {
            TrackKit kit = new TrackKit().button(0, 66, 0, UP, runDirection)
                .rail(runDirection.offsetX, 66, runDirection.offsetZ, UP, runDirection);
            RouteFinder finder = new RouteFinder(kit.trackAt(0, 66, 0), FREE);
            Stop here = new Stop(stopPoint(0, 66, 0, UP), SOUTH);
            float yaw = Step.yaw(runDirection);
            List<RouteFinder.Departure> departures = finder.departures(here, Key.W, yaw);
            assertEquals(1, departures.size());
            assertEquals(runDirection, departures.get(0).direction);
            List<Stop> stops = finder.follow(here, runDirection).stops;
            assertEquals(1, stops.size());
            assertEquals(stopPoint(runDirection.offsetX, 66, runDirection.offsetZ, UP), stops.get(0).point);
            assertTrue(
                finder.departures(here, Key.S, yaw)
                    .isEmpty());
        }
    }

    /** Floor, column, over the edge, roof and all the way back, without changing the key. */
    private static TrackKit floorWallAndRoof() {
        return new TrackKit().row(0, 0, 1, UP, SOUTH, 4)
            .inner(0, 0, 0, UP, SOUTH)
            .row(0, 1, 0, SOUTH, UP, 5)
            .outer(0, 6, 0, SOUTH, UP)
            .row(0, 6, -1, UP, NORTH, 3);
    }

    @Test
    void followsToTheEnd() {
        Track track = floorWallAndRoof().trackAt(0, 0, 4);
        RouteFinder finder = new RouteFinder(track, FREE);
        Stop bottom = new Stop(stopPoint(0, 0, 4, UP), SOUTH);
        RouteFinder.KeyRoute there = finder.follow(bottom, NORTH);
        assertFalse(there.open);
        assertEquals(stopPoint(0, 6, -3, UP), last(there.stops));
        // 3 in the floor, 5 on the wall, the edge with two stops, 3 on the roof
        assertEquals(13, there.stops.size());
        Stop top = there.stops.get(there.stops.size() - 1);
        List<Stop> back = finder.follow(top, SOUTH).stops;
        assertEquals(bottom, back.get(back.size() - 1));
        assertEquals(13, back.size());
    }

    @Test
    void stopsBeforeTheObstacle() {
        RouteFinder finder = new RouteFinder(floorWallAndRoof().trackAt(0, 0, 4), except(stopPoint(0, 4, 0, SOUTH)));
        List<Stop> stops = finder.follow(new Stop(stopPoint(0, 0, 4, UP), SOUTH), NORTH).stops;
        assertEquals(stopPoint(0, 3, 0, SOUTH), last(stops));
    }

    @Test
    void atTheFootOfTheWallTheViewCounts() {
        RouteFinder finder = new RouteFinder(floorWallAndRoof().trackAt(0, 0, 4), FREE);
        for (Stop here : new Stop[] { new Stop(stopPoint(0, 0, 1, UP), SOUTH),
            new Stop(stopPoint(0, 1, 0, SOUTH), SOUTH) }) {
            // Towards the wall: up
            RouteFinder.Departure up = finder.departures(here, Key.W, 180)
                .get(0);
            assertEquals(UP, up.direction);
            assertEquals(stopPoint(0, 1, 0, SOUTH), up.stop.point);
            // Away from it: forwards across the floor
            RouteFinder.Departure away = finder.departures(here, Key.W, 0)
                .get(0);
            assertEquals(SOUTH, away.direction);
            assertEquals(stopPoint(0, 0, 1, UP), away.stop.point);
            // Backwards away from the wall
            RouteFinder.Departure back = finder.departures(here, Key.S, 180)
                .get(0);
            assertEquals(DOWN, back.direction);
        }
    }

    /**
     * A wall with two junctions above each other, each with an arm to the right. At the bottom, the view to the wall.
     */
    private static TrackKit junctions() {
        return new TrackKit().row(0, 0, 0, SOUTH, UP, 3)
            .junction(0, 3, 0, SOUTH)
            .row(0, 4, 0, SOUTH, UP, 2)
            .junction(0, 6, 0, SOUTH)
            .row(1, 6, 0, SOUTH, EAST, 4)
            .row(0, 7, 0, SOUTH, UP, 3);
    }

    /**
     * Straight on with W, with D added only at the upper one to the right, because there is no way there at the lower
     * one.
     */
    @Test
    void turnsAtTheMatchingJunction() {
        RouteFinder finder = new RouteFinder(junctions().trackAt(0, 0, 0), FREE);
        Stop bottom = new Stop(stopPoint(0, 0, 0, SOUTH), SOUTH);
        RouteFinder.KeyRoute straight = finder.follow(bottom, UP);
        assertEquals(stopPoint(0, 9, 0, SOUTH), last(straight.stops));
        assertEquals(RouteFinder.KeyRoute.NO_TURN, straight.turnAfter);
        RouteFinder.KeyRoute turn = finder
            .follow(bottom, UP, (junction, turnedSince) -> finder.direction(junction, Key.D, 180));
        assertEquals(6, turn.turnAfter);
        assertEquals(stopPoint(4, 6, 0, SOUTH), last(turn.stops));
    }

    /** So that a queued key counts from the new view of the rider. */
    @Test
    void behindAWallCornerTheViewHasTurned() {
        Track track = new TrackKit().row(-2, 0, 0, SOUTH, EAST, 2)
            .outer(0, 0, 0, SOUTH, EAST)
            .junction(0, 0, -1, EAST)
            .row(0, 1, -1, EAST, UP, 3)
            .row(0, 0, -4, EAST, SOUTH, 3)
            .trackAt(0, 0, 0);
        List<Double> turns = new ArrayList<>();
        RouteFinder.KeyRoute keyRoute = new RouteFinder(track, FREE)
            .follow(new Stop(stopPoint(-2, 0, 0, SOUTH), SOUTH), EAST, (junction, turnedSince) -> {
                turns.add(turnedSince);
                return UP;
            });
        assertEquals(Collections.singletonList(-90.0), turns);
        assertEquals(4, keyRoute.turnAfter);
        assertEquals(stopPoint(0, 3, -1, EAST), last(keyRoute.stops));
    }

    @Test
    void aLoopNeverEnds() {
        // Once horizontally around the outside of a pillar
        TrackKit kit = new TrackKit().outer(0, 0, 0, SOUTH, EAST)
            .outer(0, 0, -1, EAST, NORTH)
            .outer(-1, 0, -1, NORTH, WEST)
            .outer(-1, 0, 0, WEST, SOUTH);
        Track track = kit.trackAt(0, 0, 0);
        assertEquals(4, track.length());
        RouteFinder.KeyRoute keyRoute = new RouteFinder(track, FREE)
            .follow(new Stop(stopPoint(0, 0, 0, SOUTH), SOUTH), EAST);
        assertTrue(keyRoute.open);
        assertEquals(RouteFinder.AHEAD, keyRoute.stops.size());
        assertEquals(new Stop(stopPoint(0, 0, 0, SOUTH), SOUTH), keyRoute.stops.get(7));
    }

    // endregion
    // region To a button

    /** Two ways up: around the left 2 blocks longer than on the right, but without corners. */
    private static TrackKit twoWays(int detour) {
        TrackKit kit = new TrackKit().junction(0, 0, 0, SOUTH)
            .junction(0, 9, 0, SOUTH)
            .row(0, 1, 0, SOUTH, UP, 8)
            .junction(-detour, 0, 0, SOUTH)
            .junction(-detour, 9, 0, SOUTH)
            .row(-detour, 1, 0, SOUTH, UP, 8);
        if (detour > 1) {
            kit.row(-detour + 1, 0, 0, SOUTH, EAST, detour - 1);
            kit.row(-detour + 1, 9, 0, SOUTH, EAST, detour - 1);
        }
        return kit;
    }

    @Test
    void takesTheShorterOneAndAvoidsObstacles() {
        Track track = twoWays(3).trackAt(0, 0, 0);
        Stop from = new Stop(stopPoint(0, 0, 0, SOUTH), SOUTH);
        StopPoint to = stopPoint(0, 9, 0, SOUTH);
        assertEquals(9, to(track, FREE, from, to).length);
        assertEquals(15, to(track, except(stopPoint(0, 5, 0, SOUTH)), from, to).length);
        assertNull(to(track, except(stopPoint(0, 5, 0, SOUTH), stopPoint(-3, 5, 0, SOUTH)), from, to));
        assertEquals(0, to(track, FREE, from, from.point).length);
    }

    /** A corner counts as much as it takes. */
    /** Looking into the world is the expensive part of a call. */
    @Test
    void looksAtEveryConnectionOnlyOnce() {
        TrackKit kit = new TrackKit();
        for (int x = 0; x < 10; x++) kit.rail(x, 66, 0, UP, EAST);
        List<StopPoint> asked = new ArrayList<>();
        RouteFinder.Free counting = (from, to) -> asked.add(to);
        to(kit.trackAt(0, 66, 0), counting, new Stop(stopPoint(0, 66, 0, UP), SOUTH), stopPoint(9, 66, 0, UP));
        assertEquals(9, asked.size(), asked.toString());
    }

    @Test
    void cornersCountAsTime() {
        Track track = new TrackKit().row(-2, 0, 0, SOUTH, EAST, 2)
            .outer(0, 0, 0, SOUTH, EAST)
            .row(0, 0, -2, EAST, SOUTH, 2)
            .trackAt(0, 0, 0);
        RouteFinder.FoundRoute found = to(
            track,
            FREE,
            new Stop(stopPoint(-2, 0, 0, SOUTH), SOUTH),
            stopPoint(0, 0, -2, EAST));
        assertEquals(4 + CORNER, found.length, 1.0E-9);
        assertTrue(
            found.positions()
                .containsAll(Arrays.asList(new BlockPos(0, 0, 0), new BlockPos(1, 0, 0), new BlockPos(1, 0, -2))));
    }

    /** On the way it counts which of the two stops is nearer. */
    @Test
    void turnsAroundIfThatIsFaster() {
        Track track = new TrackKit().row(0, 0, 0, UP, EAST, 10)
            .trackAt(0, 0, 0);
        RouteFinder.Start front = new RouteFinder.Start(new Stop(stopPoint(6, 0, 0, UP), SOUTH), 6, 0.3);
        RouteFinder.Start behind = new RouteFinder.Start(new Stop(stopPoint(5, 0, 0, UP), SOUTH), 5, 0.7);
        List<RouteFinder.Start> both = Arrays.asList(front, behind);
        RouteFinder finder = new RouteFinder(track, FREE);
        RouteFinder.FoundRoute back = finder.to(stopPoint(0, 0, 0, UP), both, CORNER);
        assertEquals(behind, back.start);
        assertEquals(5.7, back.length, 1.0E-9);
        RouteFinder.FoundRoute onwards = finder.to(stopPoint(9, 0, 0, UP), both, CORNER);
        assertEquals(front, onwards.start);
        assertEquals(3.3, onwards.length, 1.0E-9);
    }

    // endregion
    // region Without steam

    @Test
    void sinksToTheButtonBelow() {
        TrackKit kit = new TrackKit().row(0, 0, 0, SOUTH, UP, 41);
        for (int y : new int[] { 5, 20, 40 }) kit.button(0, y, 0, SOUTH, UP);
        Track track = kit.trackAt(0, 0, 0);
        assertEquals(stopPoint(0, 20, 0, SOUTH), creepsTo(track, 30));
        assertEquals(stopPoint(0, 5, 0, SOUTH), creepsTo(track, 19));
        assertEquals(stopPoint(0, 0, 0, SOUTH), creepsTo(track, 4));
        assertEquals(0, creep(track, FREE, new Stop(stopPoint(0, 20, 0, SOUTH), SOUTH)).length);
        Track withoutButton = new TrackKit().row(0, 0, 0, SOUTH, UP, 41)
            .trackAt(0, 0, 0);
        assertEquals(stopPoint(0, 0, 0, SOUTH), creepsTo(withoutButton, 30));
        assertEquals(
            stopPoint(0, 11, 0, SOUTH),
            last(
                creep(
                    withoutButton,
                    except(stopPoint(0, 10, 0, SOUTH)),
                    new Stop(stopPoint(0, 30, 0, SOUTH), SOUTH)).stops));
    }

    private static StopPoint creepsTo(Track track, int y) {
        return last(creep(track, FREE, new Stop(stopPoint(0, y, 0, SOUTH), SOUTH)).stops);
    }

    /** From the roof it goes down over the edge, never up, even if the nearer button is there. */
    @Test
    void neverCreepsUp() {
        TrackKit kit = floorWallAndRoof().button(0, 6, -3, UP, NORTH);
        Track track = kit.trackAt(0, 0, 4);
        Stop inTheWall = new Stop(stopPoint(0, 5, 0, SOUTH), SOUTH);
        // All floor rails are equally low, it takes the nearest one, so the foot of the wall
        assertEquals(stopPoint(0, 1, 0, SOUTH).inFront(), last(creep(track, FREE, inTheWall).stops).inFront());
        kit.button(0, 0, 4, UP, SOUTH);
        assertEquals(stopPoint(0, 0, 4, UP), last(creep(kit.trackAt(0, 0, 4), FREE, inTheWall).stops));
        Track withoutButtonOnTop = floorWallAndRoof().trackAt(0, 0, 4);
        Stop onTheRoof = new Stop(stopPoint(0, 6, -2, UP), SOUTH);
        assertEquals(1, last(creep(withoutButtonOnTop, FREE, onTheRoof).stops).inFront().y);
    }

    // endregion
}
