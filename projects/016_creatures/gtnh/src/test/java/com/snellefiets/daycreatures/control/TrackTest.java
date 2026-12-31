package com.snellefiets.daycreatures.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** How far somebody has walked, and how far that took them. */
class TrackTest {

    private final Track track = new Track();

    @Test
    void atFirstThereIsNothing() {
        assertEquals(0, track.walked());
        assertEquals(0, track.got());
        assertFalse(track.isFull());
    }

    @Test
    void whoWalksStraightGetsAsFarAsTheyWalk() {
        for (int i = 0; i < 100; i++) track.add(i, 0);
        assertTrue(track.isFull());
        assertEquals(Track.POINTS - 1, track.walked(), 1e-9);
        assertEquals(Track.POINTS - 1, track.got(), 1e-9);
    }

    @Test
    void whoWalksInCirclesGetsNowhere() {
        for (int i = 0; i < 100; i++) track.add(Math.cos(i * Math.PI / 5) * 2, Math.sin(i * Math.PI / 5) * 2);
        assertTrue(track.walked() > 20);
        assertEquals(0, track.got(), 1e-9);
    }
}
