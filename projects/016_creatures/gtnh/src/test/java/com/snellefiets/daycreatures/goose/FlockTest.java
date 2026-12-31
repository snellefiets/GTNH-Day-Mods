package com.snellefiets.daycreatures.goose;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

class FlockTest {

    private static final double[] HUMAN = { 0.5, FEET, 0.5 };
    private static final int DAYS = 1000;

    private static int flocks(int daysBetween, int days, long seed) {
        FlockTimer timer = new FlockTimer(new Random(seed));
        int flocks = 0;
        for (long tick = 0; tick < (long) days * FlockTimer.DAY; tick++) {
            boolean isDay = tick % FlockTimer.DAY < FlockTimer.DAY / 2;
            if (timer.tick(daysBetween, isDay)) flocks++;
        }
        return flocks;
    }

    @Test
    void comesEveryThirdDayOnAverage() {
        int flocks = flocks(3, DAYS, 1);
        assertTrue(flocks > DAYS / 3.6 && flocks < DAYS / 2.8, flocks + " flocks");
    }

    @Test
    void neverTooOftenAndNeverTooRarely() {
        for (int seed = 0; seed < 50; seed++) {
            int flocks = flocks(3, 12, seed);
            assertTrue(flocks >= 2 && flocks <= 6, flocks + " flocks");
        }
    }

    @Test
    void neverIfSwitchedOffAndNeverAtNight() {
        assertEquals(0, flocks(0, 100, 1));
        FlockTimer timer = new FlockTimer(new Random(1));
        for (int i = 0; i < 10 * FlockTimer.DAY; i++) assertFalse(timer.tick(1, false));
    }

    @Test
    void highAboveFlatLand() {
        FlockRoute route = FlockRoute.over(new DrawnWorld(), HUMAN, new Random(2));
        assertEquals(FEET + 40, route.height);
        assertTrue(route.count >= 7 && route.count <= 13);
        double[] middle = route.leader(route.ticks() / 2.0);
        assertTrue(Math.hypot(middle[0], middle[2]) <= 21, "passes at " + middle[0] + " " + middle[2]);
        double[] end = route.leader(route.ticks());
        assertTrue(Math.hypot(end[0], end[2]) >= 215);
    }

    @Test
    void everyGooseClearsAMountain() {
        for (int seed = 0; seed < 20; seed++) {
            DrawnWorld world = new DrawnWorld();
            world.fill(-40, FEET + 80, -40, 40, FEET + 80, -30, Kind.SOLID);
            FlockRoute route = FlockRoute.over(world, HUMAN, new Random(seed));
            assertNotNull(route);
            for (int tick = 0; tick < route.ticks(); tick += 5) for (int i = 0; i < route.count; i++) {
                double[] at = route.leader(tick);
                double[] place = route.place(i, tick);
                int top = world.top((int) Math.floor(at[0] + place[0]), (int) Math.floor(at[2] + place[2]));
                assertTrue(at[1] + place[1] >= top + 10, "only " + (at[1] + place[1] - top) + " above " + top);
            }
        }
    }

    @Test
    void staysAwayIfThereIsNoRoomInTheSky() {
        DrawnWorld world = new DrawnWorld();
        world.fill(-30, 240, -30, 30, 240, 30, Kind.SOLID);
        assertNull(FlockRoute.over(world, HUMAN, new Random(1)));
    }

    @Test
    void fliesInAV() {
        FlockRoute route = new FlockRoute(new double[] { 0, 0 }, 0, 100, 2);
        assertEquals(9, route.count);
        for (int i = 1; i < route.count; i++) {
            double[] place = route.place(i, 100);
            int rank = (i + 1) / 2;
            assertEquals(-1.3 * rank, place[0], 0.2);
            assertEquals((i % 2 == 0 ? -1.45 : 1.45) * rank, place[2], 0.2);
        }
    }

    @Test
    void arrivesAsItWasSent() {
        FlockRoute sent = FlockRoute.over(new DrawnWorld(), HUMAN, new Random(4));
        ByteBuf buffer = Unpooled.buffer();
        new FlockMessage(sent).toBytes(buffer);
        FlockMessage message = new FlockMessage();
        message.fromBytes(buffer);
        FlockRoute received = message.route();
        assertEquals(0, buffer.readableBytes());
        assertEquals(sent.x, received.x);
        assertEquals(sent.z, received.z);
        assertEquals(sent.direction, received.direction);
        assertEquals(sent.height, received.height);
        assertEquals(sent.count, received.count);
        assertEquals(sent.seed, received.seed);
    }
}
