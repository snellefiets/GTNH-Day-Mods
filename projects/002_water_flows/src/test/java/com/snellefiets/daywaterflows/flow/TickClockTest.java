package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Here the test sets the time. */
class TickClockTest {

    private static final long MICRO = 1000;

    private long now = Long.MAX_VALUE - 500 * MICRO;
    private int microseconds = 2000;
    private final TickClock clock = new TickClock(() -> now, () -> microseconds);

    /** Of 2000 microseconds 1800 are allowed. */
    @Test
    void itStopsAtNinetyPercent() {
        clock.begin();
        assertFalse(clock.isUp());
        now += 1799 * MICRO;
        assertFalse(clock.isUp());
        now += MICRO;
        assertTrue(clock.isUp());
        clock.end();
        assertEquals(1.8, clock.last(), 1e-9);
    }

    /** A new value applies from the next tick on, without a restart. */
    @Test
    void limitChangesInTheRunningGame() {
        clock.begin();
        microseconds = 500;
        now += 1000 * MICRO;
        assertFalse(clock.isUp());
        clock.begin();
        now += 449 * MICRO;
        assertFalse(clock.isUp());
        now += MICRO;
        assertTrue(clock.isUp());
        assertFalse(clock.hasTimeFor(MICRO));
    }

    @Test
    void everyPartHasItsShare() {
        clock.begin();
        clock.until(0.25);
        now += 449 * MICRO;
        assertFalse(clock.isUp());
        now += MICRO;
        assertTrue(clock.isUp());
        // What one part leaves over, the next one gets
        clock.until(0.75);
        assertFalse(clock.isUp());
        now += 900 * MICRO;
        assertTrue(clock.isUp());
        clock.until(1);
        assertFalse(clock.isUp());
    }

    @Test
    void whatCannotBeInterruptedMustFit() {
        clock.begin();
        clock.until(0.25);
        now += 1300 * MICRO;
        assertTrue(clock.isUp());
        assertTrue(clock.hasTimeFor(500 * MICRO));
        assertFalse(clock.hasTimeFor(501 * MICRO));
        // What takes longer than the whole time may only begin at the very start
        clock.begin();
        now += 360 * MICRO;
        assertTrue(clock.hasTimeFor(9000 * MICRO));
        now += MICRO;
        assertFalse(clock.hasTimeFor(9000 * MICRO));
        assertTrue(clock.hasTimeFor(1439 * MICRO));
        assertFalse(clock.hasTimeFor(1440 * MICRO));
    }

    @Test
    void remembersAverageAndHighest() {
        assertEquals(0, clock.average());
        for (int i = 0; i < 150; i++) {
            clock.begin();
            now += (i < 50 ? 1000 : i == 60 ? 700 : 200) * MICRO;
            clock.end();
        }
        assertEquals(0.2, clock.last(), 1e-9);
        // Only the last 100 now: 99 times 0.2 ms and once 0.7
        assertEquals(0.205, clock.average(), 1e-9);
        assertEquals(1, clock.highest(), 1e-9);
        assertEquals(0, clock.highest(), 1e-9);
    }
}
