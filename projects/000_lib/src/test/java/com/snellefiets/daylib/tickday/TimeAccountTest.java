package com.snellefiets.daylib.tickday;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TimeAccountTest {

    private static final long MILLI = 1_000_000;
    private static final double FAST = 10 * MILLI;
    private static final double SLOW = 60 * MILLI;

    private final TimeAccount account = new TimeAccount();

    /** @return the average time per tick, if there always is another step of this length */
    private double averageMillis(double tickNanos, long stepNanos) {
        int ticks = 10_000;
        long spent = 0;
        for (int i = 0; i < ticks; i++) {
            account.beginTick(tickNanos);
            while (account.hasTime()) {
                account.spend(stepNanos);
                spent += stepNanos;
            }
        }
        return (double) spent / ticks / MILLI;
    }

    @Test
    void smallStepsUseTwoMillisPerTick() {
        assertEquals(2, averageMillis(FAST, MILLI / 10), 0.01);
    }

    @Test
    void longStepsUseTheSameOnAverage() {
        assertEquals(2, averageMillis(FAST, 40 * MILLI), 0.01);
    }

    @Test
    void slowServerGivesAQuarterButNeverNothing() {
        assertEquals(0.5, averageMillis(SLOW, MILLI / 10), 0.01);
        assertEquals(0.5, averageMillis(SLOW, 40 * MILLI), 0.01);
    }

    @Test
    void unusedTimeIsNotSaved() {
        for (int i = 0; i < 100; i++) account.beginTick(FAST);
        account.spend(2 * MILLI);
        assertFalse(account.hasTime());
        account.beginTick(FAST);
        assertTrue(account.hasTime());
    }
}
