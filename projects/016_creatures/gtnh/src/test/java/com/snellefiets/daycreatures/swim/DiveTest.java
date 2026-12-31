package com.snellefiets.daycreatures.swim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DiveTest {

    private static int length(Dive dive) {
        int tick = 0;
        while (!dive.isOver(tick)) tick++;
        return tick;
    }

    @Test
    void takesThreeToSixSeconds() {
        assertEquals(Dive.SHORTEST, length(Dive.over(0, 0.1)));
        assertEquals(80, length(Dive.over(8, 0.1)));
        assertEquals(Dive.LONGEST, length(Dive.over(100, 0.1)));
    }

    @Test
    void downToTheGroundAndUpAgainWithoutAJump() {
        Dive dive = Dive.over(8, 0.1);
        double before = 0;
        boolean wasDown = false;
        for (int tick = 0; !dive.isOver(tick); tick++) {
            double depth = dive.depth(tick);
            assertTrue(Math.abs(depth - before) < 0.1, "at " + tick);
            wasDown |= depth == 1;
            before = depth;
        }
        assertTrue(wasDown);
        assertEquals(0, dive.depth(80));
        assertFalse(dive.isOver(79));
    }
}
