package com.snellefiets.daylift.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Speed, usage and catching up on the screen. Where it stops is checked by {@link RouteTest}. */
class RideRulesTest {

    private static final double SPEED = RideRules.perTick(8.6);

    /** 64 rails are 63 blocks of way. */
    @Test
    void wholeColumnUpAndDown() {
        for (int[] way : new int[][] { { 0, 63 }, { 63, 0 }, { 200, 137 } }) {
            int ticks = ticksTo(way[0], way[1], SPEED);
            assertEquals(147, ticks);
            assertEquals(7.4, ticks / 20.0, 0.5);
            assertEquals(590, ticks * RideRules.euPerTick(80) * RideRules.LITERS_PER_EU, 590 * 0.05);
        }
    }

    /** If the server or the client hangs, what the rider sees still counts. */
    @Test
    void onReleaseCountsWhatYouSee() {
        assertEquals(9.4, RideRules.seen(1.7, 9.4));
        assertEquals(13.5, RideRules.seen(15.9, 13.5));
        assertEquals(5, RideRules.seen(5, 5));
        // The rider cannot see it that far away
        assertEquals(5, RideRules.seen(5, 40));
        assertEquals(40, RideRules.seen(40, 5));
        assertEquals(5, RideRules.seen(5, Double.NaN));
    }

    /** Never beyond the end, not even at high speed. */
    @Test
    void stopsExactlyAtTheTarget() {
        for (double speed : new double[] { 0.05, 0.1, SPEED, 0.5, 1.0 }) {
            double position = 0;
            for (int i = 0; i < 2000 && position != 63; i++) {
                position = RideRules.step(position, 63, speed);
                assertTrue(position <= 63);
            }
            assertEquals(63.0, position);
            assertEquals((int) Math.ceil(63 / speed - 1.0E-6), ticksTo(0, 63, speed));
        }
    }

    /** Power units only give whole EU. */
    @Test
    void usageInWholeEu() {
        assertEquals(2, RideRules.euPerTick(80));
        assertEquals(2, RideRules.euPerTick(90));
        assertEquals(3, RideRules.euPerTick(110));
        assertEquals(0, RideRules.euPerTick(0));
        assertEquals(200, RideRules.euPerTick(8000));
    }

    /** The demand before a call has to match exactly what the ride then uses. */
    @Test
    void demandMatchesTheRide() {
        assertEquals(147, RideRules.ticks(63, SPEED));
        assertEquals(147, RideRules.ticks(-63, SPEED));
        assertEquals(0, RideRules.ticks(0, SPEED));
        for (double position : new double[] { 0, 0.43, 10.75, 17.2, 62.9 }) {
            for (double speed : new double[] { 0.05, SPEED, 0.5, 1.0 }) {
                assertEquals(ticksTo(position, 63, speed), RideRules.ticks(63 - position, speed));
                assertEquals(ticksTo(position, 0, speed), RideRules.ticks(0 - position, speed));
            }
        }
    }

    /** If client or server run slower, nothing jumps anyway, and at the end the place is exactly right. */
    @Test
    void clientCatchesUpSmoothly() {
        for (double serverTicksPerClientTick : new double[] { 0.25, 0.5, 0.75, 1, 1.25, 1.5 }) {
            for (int target : new int[] { 63, -63 }) {
                double server = 0;
                double atServer = 0;
                double shown = 0;
                double time = 0;
                int serverTicks = 0;
                for (int i = 0; i < 1000 && shown != target; i++) {
                    for (time += serverTicksPerClientTick; time >= 1; time--) {
                        server = RideRules.step(server, target, SPEED);
                        // Only every third position arrives
                        if (++serverTicks % 3 == 0) atServer = server;
                    }
                    atServer = RideRules.step(atServer, target, SPEED);
                    double before = shown;
                    shown = RideRules.catchUp(shown, atServer, target, SPEED);
                    double distance = (shown - before) * Math.signum(target);
                    assertTrue(distance >= 0 && distance <= 2 * SPEED, "step " + distance);
                    assertTrue(Math.abs(server - shown) < 8, "distance " + (server - shown));
                }
                assertEquals(target, shown);
            }
        }
    }

    /** As long as it waits, the client slowly moves it to the right position, also back. */
    @Test
    void clientMovesIntoPlaceWhileWaiting() {
        double shown = 20.4;
        for (int i = 0; i < 60; i++) shown = RideRules.catchUp(shown, 20, 63, 0);
        assertEquals(20, shown, 0.01);
    }

    private static int ticksTo(double position, double target, double speed) {
        int ticks = 0;
        while (position != target) {
            position = RideRules.step(position, target, speed);
            ticks++;
        }
        return ticks;
    }
}
