package com.snellefiets.daylightball;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ThrowTest {

    private static final double EXACT = 1e-9;
    private static final double EYE = 1.62;

    @Test
    void fliesWhereThePlayerLooks() {
        assertDirection(0, 0, 0, 0, 1);
        assertDirection(90, 0, -1, 0, 0);
        assertDirection(180, 0, 0, 0, -1);
        assertDirection(270, 0, 1, 0, 0);
        assertDirection(-90, 0, 1, 0, 0);
        assertDirection(0, -90, 0, 1, 0);
        assertDirection(0, 90, 0, -1, 0);
    }

    @Test
    void alwaysEquallyFast() {
        for (int yaw = -180; yaw < 180; yaw += 15) {
            for (int pitch = -90; pitch <= 90; pitch += 15) {
                assertEquals(Throw.SPEED, speed(thrown(yaw, pitch)), EXACT);
            }
        }
    }

    /** Next to a wall the eye is 0.3 blocks away from it, the ball is 0.25 wide. */
    @Test
    void doesNotStartInsideTheWall() {
        for (int yaw = -180; yaw < 180; yaw += 5) {
            Throw flight = thrown(yaw, 0);
            assertTrue(Math.abs(flight.startX) + 0.125 < 0.3);
            assertTrue(Math.abs(flight.startZ) + 0.125 < 0.3);
        }
    }

    /** At least 25 blocks when thrown at an upward angle. */
    @Test
    void fliesFarEnough() {
        assertEquals(29.6, distance(-20), 0.1);
        assertEquals(32.9, distance(-45), 0.1);
    }

    private static Throw thrown(float yaw, float pitch) {
        return new Throw(0, EYE, 0, yaw, pitch);
    }

    private static double speed(Throw flight) {
        return Math.sqrt(flight.speedX * flight.speedX + flight.speedY * flight.speedY + flight.speedZ * flight.speedZ);
    }

    private static void assertDirection(float yaw, float pitch, double x, double y, double z) {
        Throw flight = thrown(yaw, pitch);
        assertEquals(x * Throw.SPEED, flight.speedX, EXACT);
        assertEquals(y * Throw.SPEED, flight.speedY, EXACT);
        assertEquals(z * Throw.SPEED, flight.speedZ, EXACT);
    }

    /** Calculates like EntityItem: first gravity pulls, then it moves, then the air slows it down. */
    private static double distance(float pitch) {
        Throw flight = thrown(0, pitch);
        double y = flight.startY;
        double z = flight.startZ;
        double speedY = flight.speedY;
        double speedZ = flight.speedZ;
        while (y > 0) {
            speedY -= 0.04;
            y += speedY;
            z += speedZ;
            speedY *= 0.98;
            speedZ *= 0.98;
        }
        return z;
    }
}
