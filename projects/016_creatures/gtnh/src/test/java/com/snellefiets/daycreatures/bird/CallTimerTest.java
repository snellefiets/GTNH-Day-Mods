package com.snellefiets.daycreatures.bird;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

class CallTimerTest {

    private static final int HOUR = 60 * 60 * 20;

    private final CallTimer timer = new CallTimer(new Random(4));

    @Test
    void neverTwoBirdsAtOnceAndNoneAllTheTime() {
        int calls = 0;
        int[] last = { -HOUR, -HOUR, -HOUR };
        int lastOfAll = -HOUR;
        for (int now = 0; now < HOUR; now++) {
            timer.tick();
            int bird = now % last.length;
            boolean neverCalled = last[bird] < 0;
            if (!timer.lets(neverCalled ? -1 : now - last[bird])) continue;
            assertTrue(now - lastOfAll >= CallTimer.ANY_BIRD);
            assertTrue(now - last[bird] >= CallTimer.SAME_BIRD);
            lastOfAll = last[bird] = now;
            calls++;
        }
        assertTrue(calls > 30 && calls < 90, calls + " calls in an hour");
    }

    @Test
    void itIsQuietAtFirst() {
        for (int i = 1; i < CallTimer.ANY_BIRD; i++) {
            timer.tick();
            assertFalse(timer.lets(-1));
        }
    }

    @Test
    void geeseCallAgainAndAgain() {
        int calls = 0;
        for (int i = 0; i < HOUR; i++) {
            timer.tick();
            if (timer.letsGeese()) calls++;
        }
        assertTrue(calls >= HOUR / (CallTimer.GEESE * 3 / 2) && calls <= HOUR / CallTimer.GEESE + 1, calls + " calls");
    }
}
