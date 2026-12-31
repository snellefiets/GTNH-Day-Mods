package com.snellefiets.daycreatures.mind;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PatienceTest {

    private static final int MINUTE = 60 * 20;

    private final Patience patience = new Patience();
    private int now;

    /** Fails four times at this place, then it has to rest for exactly so long. */
    private void restsFor(int minutes, double x, double z) {
        for (int i = 0; i < 3; i++) {
            patience.failed(x, z, now);
            assertFalse(patience.isResting(now), "it may try again at once");
        }
        patience.failed(x, z, now);
        now += minutes * MINUTE - 1;
        assertTrue(patience.isResting(now), "still " + minutes + " minutes");
        now++;
        assertFalse(patience.isResting(now), "no longer than " + minutes + " minutes");
    }

    @Test
    void restsTwiceAsLongEachTime() {
        for (int minutes : new int[] { 1, 2, 4, 8, 8 }) restsFor(minutes, 0, 0);
    }

    @Test
    void theTreeInsideTheFenceIsNoWayOut() {
        restsFor(1, 4, 4);
        patience.arrived(0, 0);
        restsFor(2, -4, -4);
        patience.arrived(-4, 4);
        restsFor(4, 4, 0);
    }

    @Test
    void theTreeInsideTheFenceDoesNotCountBetweenTwoFailures() {
        patience.failed(4, 0, now);
        patience.failed(4, 0, now);
        patience.arrived(0, 0);
        patience.failed(4, 0, now);
        patience.failed(4, 0, now);
        assertTrue(patience.isResting(now));
    }

    @Test
    void whoGetsAwayStartsAnew() {
        restsFor(1, 0, 0);
        for (int i = 0; i < 4; i++) patience.failed(0, 0, now);
        assertTrue(patience.isResting(now));
        patience.arrived(20, 0);
        assertFalse(patience.isResting(now));
        assertEquals(0, patience.failures());
        restsFor(1, 20, 0);
    }
}
