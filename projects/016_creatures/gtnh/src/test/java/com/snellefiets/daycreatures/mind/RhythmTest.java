package com.snellefiets.daycreatures.mind;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RhythmTest {

    private static final long EVENING = 13500;
    private static final long MIDNIGHT = 18000;
    private static final long NOON = 6000;
    private static final long WHOLE_DAY = 24000;

    @Test
    void mostSleepAsSoonAsItIsDark() {
        assertTrue(Rhythm.NIGHT.sleeps(false, EVENING));
        assertFalse(Rhythm.NIGHT.sleeps(true, NOON));
    }

    @Test
    void aFoxIsStillOutInTheEvening() {
        assertFalse(Rhythm.LATE.sleeps(false, EVENING));
        assertTrue(Rhythm.LATE.sleeps(false, MIDNIGHT));
        assertFalse(Rhythm.LATE.sleeps(true, NOON));
    }

    @Test
    void aHedgehogSleepsAllDay() {
        assertTrue(Rhythm.DAY.sleeps(true, NOON));
        assertFalse(Rhythm.DAY.sleeps(false, EVENING));
        assertFalse(Rhythm.DAY.sleeps(false, MIDNIGHT));
    }

    @Test
    void anyDayIsTheSame() {
        assertTrue(Rhythm.LATE.sleeps(false, 12 * WHOLE_DAY + MIDNIGHT));
        assertFalse(Rhythm.LATE.sleeps(true, 12 * WHOLE_DAY + NOON));
    }

    @Test
    void aMouseNeverSleepsForLong() {
        assertFalse(Rhythm.NEVER.sleeps(false, MIDNIGHT));
    }
}
