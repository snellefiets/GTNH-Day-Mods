package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SeepClockTest {

    private static final long BLOCK = 7;
    private static final int TICKS = 20;

    private final SeepClock clock = new SeepClock();

    private void pass(int ticks) {
        for (int i = 0; i < ticks; i++) {
            clock.tick();
        }
    }

    @Test
    void aBlockRestsExactlyThisLong() {
        assertFalse(clock.isResting(BLOCK));
        clock.rest(BLOCK, TICKS);
        assertFalse(clock.isResting(BLOCK + 1));
        pass(TICKS - 1);
        assertTrue(clock.isResting(BLOCK));
        pass(1);
        assertFalse(clock.isResting(BLOCK));
    }

    /** Liquid only comes by every few ticks. On average it still has to be the time that is set. */
    @Test
    void comingLateDoesNotSlowItDown() {
        int steps = 0;
        for (int tick = 0; tick < 100 * TICKS; tick += 3) {
            if (!clock.isResting(BLOCK)) {
                clock.rest(BLOCK, TICKS);
                steps++;
            }
            pass(3);
        }
        assertEquals(100, steps, 1);
    }

    /** What nobody used for a while is not caught up on. */
    @Test
    void aLongBreakIsNotCaughtUpOn() {
        clock.rest(BLOCK, TICKS);
        pass(10 * TICKS);
        clock.rest(BLOCK, TICKS);
        assertTrue(clock.isResting(BLOCK));
        pass(TICKS - 1);
        assertTrue(clock.isResting(BLOCK));
    }

    @Test
    void whatIsOverIsForgotten() {
        for (int block = 0; block < 100; block++) {
            clock.rest(block, TICKS);
        }
        assertEquals(100, clock.size());
        pass(2000);
        assertEquals(0, clock.size());
    }
}
