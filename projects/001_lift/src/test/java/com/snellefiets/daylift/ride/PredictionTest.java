package com.snellefiets.daylift.ride;

import static com.snellefiets.daylift.track.TrackKit.stopPoint;
import static net.minecraftforge.common.util.ForgeDirection.EAST;
import static net.minecraftforge.common.util.ForgeDirection.NORTH;
import static net.minecraftforge.common.util.ForgeDirection.SOUTH;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static net.minecraftforge.common.util.ForgeDirection.WEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daylift.DefaultConfig;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackKit;

/** What the rider sees on the client, tick by tick. */
class PredictionTest {

    private static final double SPEED = RideRules.perTick(8.6);
    private static final double CORNER = 8.6 * 0.4;

    @BeforeEach
    void setDefaults() {
        DefaultConfig.set();
    }

    /** Across the floor to a wall in the north and up there. */
    private static float yawAfterwards(ForgeDirection cartFacing, float yaw, double start) {
        Stop first = new Stop(stopPoint(0, 0, 3, UP), cartFacing);
        List<Stop> after = Arrays.asList(
            new Stop(stopPoint(0, 0, 2, UP), cartFacing),
            new Stop(stopPoint(0, 0, 1, UP), cartFacing),
            new Stop(stopPoint(0, 1, 0, SOUTH), SOUTH),
            new Stop(stopPoint(0, 2, 0, SOUTH), SOUTH));
        Route route = Route.standing(first, CORNER)
            .changed(new Route.Change(0, 1, 0), after, CORNER, stopPoint -> false);
        Prediction prediction = new Prediction();
        RideStatus.Motion motion = new RideStatus.Motion(start, route.end(1), 0, (float) SPEED);
        prediction.receive(route, new RideStatus(motion, (byte) 0, null));
        for (int i = 0; i < 60; i++) yaw += prediction.tick(true, yaw);
        assertEquals(route.end(1), prediction.position(), 1.0E-6);
        return yaw;
    }

    /** Where the rider looks afterwards, even if the turn begins or ends in the middle of a tick. */
    @Test
    void atTheFootOfTheWall() {
        for (double start = 0; start < SPEED; start += SPEED / 7) {
            for (ForgeDirection cartFacing : new ForgeDirection[] { SOUTH, WEST, NORTH, EAST }) {
                for (int skew = -40; skew <= 40; skew += 10) {
                    String caseName = cartFacing + " " + skew + " from " + start;
                    // The rider is already looking at the wall: nothing turns
                    assertEquals(180 + skew, yawAfterwards(cartFacing, 180 + skew, start), 0.01, caseName);
                }
            }
            for (int skew = -40; skew <= 40; skew += 10) {
                // The rider stands with their back to the cart and turns with it towards the wall
                assertEquals(180 + skew, yawAfterwards(EAST, 90 + skew, start), 0.01);
                assertEquals(180 + skew, yawAfterwards(WEST, 270 + skew, start), 0.01);
                // Afterwards the rider would still not look at the wall, so the view stays as it was
                assertEquals(270 + skew, yawAfterwards(EAST, 270 + skew, start), 0.01);
                assertEquals(90 + skew, yawAfterwards(WEST, 90 + skew, start), 0.01);
                assertEquals(skew, yawAfterwards(EAST, skew, start), 0.01);
            }
        }
    }

    // region Releasing a key

    private static final PressedKeys W = new PressedKeys(1, 0, false);

    /** A floor to the north with buttons at the start and at the 20th block, W is held and the server drives. */
    private final Journey server = new Journey();
    private Prediction client = new Prediction();

    private void setOff() {
        Track track = new TrackKit().row(0, 0, 0, UP, NORTH, 60)
            .button(0, 0, 0, UP, NORTH)
            .button(0, 0, -20, UP, NORTH)
            .trackAt(0, 0, 0);
        server.attach(new Stop(stopPoint(0, 0, 0, UP), SOUTH));
        KeyDriver driver = new KeyDriver(server);
        driver.report(new RiderInput(W, 180, true, 0));
        assertTrue(driver.setOff(track, (from, to) -> true));
        client = new Prediction();
        client.receive(server.route(), status(1, Key.W));
    }

    private RideStatus status(int reports, Key leading) {
        RideStatus.Motion motion = new RideStatus.Motion(
            server.position(),
            server.target(),
            server.start(),
            (float) SPEED);
        return new RideStatus(motion, (byte) reports, leading);
    }

    private void drive(int ticks) {
        for (int i = 0; i < ticks; i++) {
            server.moveTo(server.next(SPEED));
            client.tick(true, 180);
        }
    }

    /** The client stops by itself, and the server gets to the same spot once it hears of it. */
    @Test
    void afterReleasingBothStopAtTheSameSpot() {
        for (int ticks = 1; ticks < 100; ticks++) {
            setOff();
            drive(ticks);
            client.keysChanged(W, PressedKeys.NONE);
            double seen = client.position();
            // The server hears of it only 4 ticks later
            drive(4);
            double stop = server.stopAfterRelease(seen);
            server.aimAt(stop);
            client.receive(null, status(2, null));
            drive(60);
            assertEquals(stop, server.position(), 1.0E-6, "after " + ticks);
            assertEquals(stop, client.position(), 1.0E-3, "after " + ticks);
        }
    }

    /** As long as the server knows nothing of it, the client already stands where it will stop. */
    @Test
    void doesNotGoTooFarAndComeBack() {
        for (int ticks = 1; ticks < 100; ticks++) {
            setOff();
            drive(ticks);
            client.keysChanged(W, PressedKeys.NONE);
            double stop = server.stopAfterRelease(client.position());
            drive(60);
            assertEquals(stop, client.position(), 1.0E-6, "after " + ticks);
            assertTrue(server.position() > stop + 10);
        }
    }

    @Test
    void anotherKeyOrShift() {
        setOff();
        drive(20);
        // W is still held, so it goes on
        client.keysChanged(W, new PressedKeys(1, -1, false));
        drive(10);
        assertEquals(server.position(), client.position(), 1.0E-3);
        // With Shift it stops, even though W is still held
        client.keysChanged(W, new PressedKeys(1, 0, true));
        double stop = server.stopAfterRelease(client.position());
        drive(30);
        assertEquals(stop, client.position(), 1.0E-6);
    }

    // endregion

    /** A small distance is evened out bit by bit, a big one at once. Otherwise it would race across the map. */
    @Test
    void jumpsOnlyIfItIsFarAway() {
        setOff();
        server.moveTo(RideRules.MAX_LAG - 1);
        client.receive(null, status(1, Key.W));
        assertEquals(0, client.position());
        server.moveTo(RideRules.MAX_LAG + 1);
        client.receive(null, status(1, Key.W));
        assertEquals(RideRules.MAX_LAG + 1, client.position());
    }

    /** The first packet may have been lost, without a route there is nothing to show. */
    @Test
    void nothingKnownWithoutARoute() {
        client.receive(null, status(1, null));
        assertFalse(client.isKnown());
        setOff();
        assertTrue(client.isKnown());
    }
}
