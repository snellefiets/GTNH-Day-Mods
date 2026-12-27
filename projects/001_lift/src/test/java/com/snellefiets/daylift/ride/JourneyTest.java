package com.snellefiets.daylift.ride;

import static com.snellefiets.daylift.track.TrackKit.stopPoint;
import static net.minecraftforge.common.util.ForgeDirection.EAST;
import static net.minecraftforge.common.util.ForgeDirection.NORTH;
import static net.minecraftforge.common.util.ForgeDirection.SOUTH;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daylift.DefaultConfig;
import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackKit;

/** Where the platform stops when something happens on the way, and what following the keys makes of the route. */
class JourneyTest {

    private static final RouteFinder.Free FREE = (from, to) -> true;
    private static final float TOWARDS_NORTH = 180;
    private static final PressedKeys W = new PressedKeys(1, 0, false);
    private static final PressedKeys S = new PressedKeys(-1, 0, false);
    private static final PressedKeys W_AND_D = new PressedKeys(1, -1, false);

    private final Journey journey = new Journey();
    private final KeyDriver driver = new KeyDriver(journey);
    private Track track;

    @BeforeEach
    void setDefaults() {
        DefaultConfig.set();
    }

    private void standAt(TrackKit kit, StopPoint stopPoint) {
        track = kit.trackAt(stopPoint.rail.x, stopPoint.rail.y, stopPoint.rail.z);
        ForgeDirection cartFacing = stopPoint.inFloor() ? SOUTH : stopPoint.face;
        journey.attach(new Stop(stopPoint, cartFacing));
    }

    private void press(PressedKeys keys) {
        driver.report(new RiderInput(keys, TOWARDS_NORTH, true, journey.position()));
    }

    /** Presses the key and drives this far. */
    private void drive(PressedKeys keys, double distance) {
        press(keys);
        assertTrue(driver.setOff(track, FREE));
        journey.moveTo(journey.position() + distance * journey.heading());
    }

    private double height(double position) {
        return journey.poseAt(position).y;
    }

    private static TrackKit column() {
        return new TrackKit().row(0, 0, 0, SOUTH, UP, 40);
    }

    private static TrackKit floor() {
        return new TrackKit().row(0, 0, 0, UP, NORTH, 40);
    }

    // region Stopping on the way

    /** On a column always downwards, otherwise the plate would slip through the feet of whoever has landed on it. */
    @Test
    void verticallyItStopsAtTheLowerOne() {
        standAt(column(), stopPoint(0, 20, 0, SOUTH));
        drive(W, 3.4);
        assertEquals(23, height(journey.stopAhead()));
        assertEquals(23, height(journey.stopBehind()));
        journey.attach(new Stop(stopPoint(0, 20, 0, SOUTH), SOUTH));
        driver.releaseAll();
        drive(S, 3.4);
        assertEquals(16, height(journey.stopAhead()));
        assertEquals(16, height(journey.stopBehind()));
    }

    @Test
    void horizontallyItStopsAheadOrBehind() {
        standAt(floor(), stopPoint(0, 0, -20, UP));
        drive(W, 3.4);
        assertEquals(4, journey.stopAhead());
        assertEquals(3, journey.stopBehind());
        assertEquals(stopPoint(0, 0, -23, UP), journey.lastStop().point);
        assertEquals(3, journey.wayBack());
        assertEquals(4, journey.nextStop(journey.position()));
        // The rider sees it a little further back
        assertEquals(3, journey.nextStop(2.9));
    }

    @Test
    void whoComesBackCanGetOut() {
        standAt(floor(), stopPoint(0, 0, -20, UP));
        drive(S, 3.4);
        double cameFrom = journey.poseAt(journey.wayBack()).z;
        assertEquals(-16.5, cameFrom, 1.0E-9);
    }

    // endregion
    // region Following the keys

    /** Forwards and back again, and every place keeps its position. */
    @Test
    void turningAroundRunsTheRouteBackwards() {
        standAt(column(), stopPoint(0, 20, 0, SOUTH));
        drive(W, 3);
        assertEquals(1, journey.heading());
        assertEquals(19, journey.target());
        driver.report(new RiderInput(PressedKeys.NONE, TOWARDS_NORTH, true, journey.position()));
        drive(S, 1);
        assertEquals(-1, journey.heading());
        assertEquals(2, journey.position());
        assertEquals(22, height(journey.position()));
        assertEquals(-20, journey.target());
        assertEquals(3, journey.start());
    }

    @Test
    void aKeyThatLeadsNowhere() {
        standAt(column(), stopPoint(0, 39, 0, SOUTH));
        press(W);
        assertFalse(driver.setOff(track, FREE));
        assertTrue(journey.hasArrived());
    }

    /** W up the column, D already held: at the junction it turns, and from then on D is leading. */
    @Test
    void theQueuedKeyTakesOverBehindTheJunction() {
        TrackKit kit = new TrackKit().row(0, 0, 0, SOUTH, UP, 5)
            .junction(0, 5, 0, SOUTH)
            .row(0, 6, 0, SOUTH, UP, 5)
            .row(1, 5, 0, SOUTH, EAST, 6);
        standAt(kit, stopPoint(0, 0, 0, SOUTH));
        press(W);
        drive(W_AND_D, 0);
        // Pressed at the same moment: the last one counts first, but D leads nowhere here
        assertEquals(Key.W, driver.leading());
        assertEquals(5 + 6, journey.target());
        journey.moveTo(4.9);
        driver.checkTurn();
        assertEquals(Key.W, driver.leading());
        journey.moveTo(5.1);
        driver.checkTurn();
        assertEquals(Key.D, driver.leading());
    }

    /** At the foot of a wall there are two stops at the same place. */
    @Test
    void twoStopsAtTheFootOfAWall() {
        TrackKit kit = new TrackKit().row(0, 0, 1, UP, SOUTH, 5)
            .inner(0, 0, 0, UP, SOUTH)
            .row(0, 1, 0, SOUTH, UP, 5);
        standAt(kit, stopPoint(0, 0, 4, UP));
        drive(W, 3);
        assertTrue(journey.standsAtStop());
        assertEquals(
            2,
            journey.stopsHere()
                .size());
        journey.moveTo(1.5);
        assertEquals(
            2,
            journey.stopsHere()
                .size());
        journey.moveTo(1);
        assertEquals(
            1,
            journey.stopsHere()
                .size());
    }

    /** On a long track it only plans ahead bit by bit. */
    @Test
    void longRoutesGrowInTime() {
        standAt(new TrackKit().row(0, 0, 0, UP, NORTH, 400), stopPoint(0, 0, 0, UP));
        drive(W, 1);
        assertFalse(journey.needsMoreRoute());
        double end = journey.target();
        journey.moveTo(end - 20);
        assertTrue(journey.needsMoreRoute());
        driver.replan(track, FREE);
        assertFalse(journey.needsMoreRoute());
        assertTrue(journey.target() > end);
        // After releasing it does not go on anymore
        journey.moveTo(journey.target() - 20);
        driver.stopFollowing();
        assertFalse(journey.needsMoreRoute());
    }

    /** Horizontally around the outside of a wall corner, W held all the time and D released behind it. */
    private void aroundTheCornerWithWHeld(boolean turnsAlong) {
        TrackKit kit = new TrackKit().row(-5, 0, 0, SOUTH, EAST, 5)
            .outer(0, 0, 0, SOUTH, EAST)
            .row(0, 0, -5, EAST, SOUTH, 5);
        standAt(kit, stopPoint(-3, 0, 0, SOUTH));
        driver.report(new RiderInput(W, TOWARDS_NORTH, turnsAlong, 0));
        driver.report(new RiderInput(W_AND_D, TOWARDS_NORTH, turnsAlong, 0));
        assertTrue(driver.setOff(track, FREE));
        assertEquals(Key.D, driver.leading());
        double behindTheCorner = journey.target() - 3;
        journey.moveTo(behindTheCorner);
        driver.report(new RiderInput(W, TOWARDS_NORTH, turnsAlong, behindTheCorner));
    }

    /** The rider still looks at the wall, there W leads nowhere without a way up. */
    @Test
    void aHeldKeyTurnsAlongAtAWallCorner() {
        aroundTheCornerWithWHeld(true);
        assertFalse(driver.setOff(track, FREE));
    }

    /** Whoever has turned that off in the config looks north all the time, and that is along the second wall. */
    @Test
    void withoutTurningAlongTheOldViewCounts() {
        aroundTheCornerWithWHeld(false);
        assertTrue(driver.setOff(track, FREE));
        assertEquals(Key.W, driver.leading());
        assertEquals(1, journey.heading());
    }

    // endregion
    // region Calling and sinking

    @Test
    void fromTheMiddleOfAStepInBothDirections() {
        standAt(column(), stopPoint(0, 20, 0, SOUTH));
        drive(W, 3.4);
        RouteFinder finder = new RouteFinder(track, FREE);
        assertEquals(23, height(taken(finder, 23)));
        assertEquals(-1, journey.heading());
        journey.moveTo(3.4);
        assertEquals(30, height(taken(finder, 30)));
        assertEquals(1, journey.heading());
        // It stays where it is
        assertEquals(23.4, journey.pose().y, 1.0E-9);
    }

    private double taken(RouteFinder finder, int height) {
        return journey.take(journey.findRoute(finder, stopPoint(0, height, 0, SOUTH)), track);
    }

    /** Between two stops the upper one is no way down. */
    @Test
    void withoutSteamItNeverStartsUpwards() {
        TrackKit kit = column().button(0, 24, 0, SOUTH, UP);
        standAt(kit, stopPoint(0, 20, 0, SOUTH));
        drive(W, 3.6);
        double bottom = journey.take(journey.findWayDown(new RouteFinder(track, FREE)), track);
        assertEquals(0, height(bottom));
    }

    @Test
    void alreadyThere() {
        standAt(column(), stopPoint(0, 20, 0, SOUTH));
        assertEquals(journey.position(), taken(new RouteFinder(track, FREE), 20));
    }

    // endregion
}
