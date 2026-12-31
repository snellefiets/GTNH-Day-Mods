package com.snellefiets.daycreatures.goose;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;

/** A client only hears of a few numbers, as float, and has to see the same flock as the server. */
class FlockSpawnTest {

    private static final double[][] HUMANS = { { 0.5, 70, 0.5 }, { 100_000.5, 70, -250_000.5 } };
    private static final double CLOSE_ENOUGH = 0.1;

    @Test
    void theClientSeesTheSameFlock() {
        Random random = new Random(6);
        for (int i = 0; i < 50; i++) {
            FlockRoute server = FlockRoute.over(new DrawnWorld(), HUMANS[i % HUMANS.length], random);
            double[] start = { (float) server.x, (float) server.z };
            FlockRoute client = new FlockRoute(start, (float) server.direction, (float) server.height, server.seed);
            assertEquals(server.count, client.count);
            assertEquals(server.ticks(), client.ticks());
            for (double ticks = 0; ticks <= server.ticks(); ticks += 50) {
                assertArrayEquals(server.leader(ticks), client.leader(ticks), CLOSE_ENOUGH);
                assertArrayEquals(server.place(3, ticks), client.place(3, ticks), CLOSE_ENOUGH);
            }
        }
    }
}
