package com.snellefiets.daylift.ride;

import static com.snellefiets.daylift.track.TrackKit.stopPoint;
import static net.minecraftforge.common.util.ForgeDirection.SOUTH;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daylift.DefaultConfig;
import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackKit;

/** A ride to a stop without a key, on a column with buttons. */
class HeadForStopTest {

    private static final RouteFinder.Free FREE = (from, to) -> true;
    private static final float TOWARDS_NORTH = 180;
    private static final PressedKeys W = new PressedKeys(1, 0, false);
    private static final PressedKeys S = new PressedKeys(-1, 0, false);

    private final Journey journey = new Journey();
    private final KeyDriver driver = new KeyDriver(journey);
    private final Track track = new TrackKit().row(0, 0, 0, SOUTH, UP, 40)
        .button(0, 5, 0, SOUTH, UP)
        .button(0, 20, 0, SOUTH, UP)
        .trackAt(0, 0, 0);

    @BeforeEach
    void standAtTheLowerButton() {
        DefaultConfig.set();
        journey.attach(new Stop(stopPoint(0, 5, 0, SOUTH), SOUTH));
    }

    private boolean press(PressedKeys keys) {
        return driver.report(new RiderInput(keys, TOWARDS_NORTH, true, journey.position()));
    }

    private double headFor(int height) {
        StopPoint stop = stopPoint(0, height, 0, SOUTH);
        double target = driver.headFor(stop, journey.findRoute(new RouteFinder(track, FREE), stop), track);
        journey.aimAt(target);
        return target;
    }

    private double heightAt(double position) {
        return journey.poseAt(position).y;
    }

    @Test
    void itGoesToTheStopUpAndBackDown() {
        journey.moveTo(headFor(20));
        assertEquals(20, heightAt(journey.position()));
        journey.moveTo(headFor(5));
        assertEquals(5, heightAt(journey.position()));
    }

    @Test
    void whatWasHeldBeforeDoesNotCount() {
        press(W);
        headFor(20);
        assertFalse(driver.isAnyPressed());
    }

    @Test
    void aKeyEndsTheRideToAStop() {
        headFor(20);
        journey.moveTo(journey.position() + 3.4);
        assertTrue(driver.changesRide(press(S)));
        assertTrue(driver.setOff(track, FREE));
        assertEquals(Key.S, driver.leading());
        assertTrue(heightAt(journey.target()) < heightAt(journey.position()));
    }

    @Test
    void lettingGoMeansNothingOnTheWayToAStop() {
        press(W);
        press(PressedKeys.NONE);
        headFor(20);
        assertFalse(driver.changesRide(press(PressedKeys.NONE)));
        assertTrue(driver.changesRide(press(W)));
    }

    @Test
    void afterTheRideTheKeysCountAsBefore() {
        headFor(20);
        driver.stopFollowing();
        assertNull(driver.destination());
        assertTrue(driver.changesRide(false));
    }
}
