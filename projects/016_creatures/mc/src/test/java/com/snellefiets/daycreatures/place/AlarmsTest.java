package com.snellefiets.daycreatures.place;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AlarmsTest {

    private static final int FOX = 7;

    private final Alarms alarms = new Alarms();

    @Test
    void oneHearsItCloseByAndNotFarAway() {
        alarms.raise(0, 0, FOX, 100);
        assertNotNull(alarms.heardAt(20, 0, 100));
        assertNull(alarms.heardAt(30, 0, 100));
    }

    @Test
    void afterAFewSecondsItIsOver() {
        alarms.raise(0, 0, FOX, 100);
        assertNotNull(alarms.heardAt(0, 0, 200));
        assertNull(alarms.heardAt(0, 0, 300));
    }

    @Test
    void theLatestOneCounts() {
        alarms.raise(0, 0, 1, 100);
        alarms.raise(5, 0, 2, 110);
        assertEquals(2, alarms.heardAt(0, 0, 120).danger);
    }

    /** Who runs along does so at once or not at all. */
    @Test
    void deerThatLeapOffAreForgottenSooner() {
        alarms.bolt(0, 0, FOX, 100);
        assertEquals(FOX, alarms.boltAt(20, 0, 110).danger);
        assertNull(alarms.boltAt(30, 0, 110));
        assertNull(alarms.boltAt(0, 0, 200));
    }

    @Test
    void aLeapIsNotACall() {
        alarms.bolt(0, 0, FOX, 100);
        assertNull(alarms.heardAt(0, 0, 100));
        alarms.raise(0, 0, 1, 101);
        assertEquals(FOX, alarms.boltAt(0, 0, 102).danger);
    }

    /** Otherwise one call would wander through the whole wood. */
    @Test
    void whoOnlyHeardItIsNotAWitness() {
        alarms.raise(0, 0, FOX, 100);
        Alarms.Alarm heard = alarms.heardAt(20, 0, 101);
        assertTrue(heard.isFirstHand());
        alarms.repeat(20, 0, heard, 102);
        Alarms.Alarm repeated = alarms.heardAt(40, 0, 103);
        assertFalse(repeated.isFirstHand());
        assertEquals(FOX, repeated.danger);
    }
}
