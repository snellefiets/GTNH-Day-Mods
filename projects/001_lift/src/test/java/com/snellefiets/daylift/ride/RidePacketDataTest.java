package com.snellefiets.daylift.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/**
 * Everything that client and server tell each other about a ride, there and back. The route is in {@link RouteTest}.
 */
class RidePacketDataTest {

    @Test
    void whatTheRiderDoes() {
        RiderInput sent = new RiderInput(new PressedKeys(-1, 1, true), 123.5F, true, 41.25);
        RiderInput arrived = copy(sent);
        assertEquals(sent.keys, arrived.keys);
        assertEquals(123.5F, arrived.yaw);
        assertTrue(arrived.turnsAlong);
        assertEquals(41.25, arrived.seen);
        // The other way around, so that nothing is mixed up
        arrived = copy(new RiderInput(new PressedKeys(1, -1, false), -90, false, -3.5));
        assertEquals(1, arrived.keys.forward);
        assertEquals(-1, arrived.keys.side);
        assertFalse(arrived.keys.shift);
        assertEquals(-90, arrived.yaw);
        assertFalse(arrived.turnsAlong);
        assertEquals(-3.5, arrived.seen);
    }

    private static RiderInput copy(RiderInput input) {
        ByteBuf data = Unpooled.buffer();
        input.write(data);
        RiderInput copy = RiderInput.read(data);
        assertEquals(0, data.readableBytes());
        return copy;
    }

    @Test
    void howTheRideIsGoing() {
        for (Key leading : Key.values()) {
            RideStatus arrived = copy(status(1.5, 60, -2.25, 0.43F, 200, leading));
            assertEquals(1.5, arrived.motion.position);
            assertEquals(60, arrived.motion.target);
            assertEquals(-2.25, arrived.motion.start);
            assertEquals(0.43F, arrived.motion.speed);
            assertEquals((byte) 200, arrived.reports);
            assertSame(leading, arrived.leading);
        }
        assertNull(copy(status(0, 0, 0, 0, 0, null)).leading);
    }

    private static RideStatus status(double position, double target, double start, float speed, int reports,
        Key leading) {
        return new RideStatus(new RideStatus.Motion(position, target, start, speed), (byte) reports, leading);
    }

    private static RideStatus copy(RideStatus status) {
        ByteBuf data = Unpooled.buffer();
        status.write(data);
        RideStatus copy = RideStatus.read(data);
        assertEquals(0, data.readableBytes());
        return copy;
    }

    /** Otherwise it would send every tick, or the client would miss something. */
    @Test
    void whatCountsAsNew() {
        RideStatus before = status(1, 60, 0, 0.43F, 7, Key.W);
        assertTrue(status(2, 60, 0, 0.43F, 7, Key.W).isSameExceptPosition(before));
        assertFalse(status(1, 61, 0, 0.43F, 7, Key.W).isSameExceptPosition(before));
        assertFalse(status(1, 60, 1, 0.43F, 7, Key.W).isSameExceptPosition(before));
        assertFalse(status(1, 60, 0, 0, 7, Key.W).isSameExceptPosition(before));
        assertFalse(status(1, 60, 0, 0.43F, 8, Key.W).isSameExceptPosition(before));
        assertFalse(status(1, 60, 0, 0.43F, 7, null).isSameExceptPosition(before));
        assertFalse(before.isSameExceptPosition(null));
    }
}
