package com.snellefiets.daylift.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.Test;

/** Which keys the server hears of. */
class KeyReportsTest {

    private static final PressedKeys W = new PressedKeys(1, 0, false);
    private static final PressedKeys D = new PressedKeys(0, -1, false);
    private static final PressedKeys W_AND_D = new PressedKeys(1, -1, false);

    private final KeyReports reports = new KeyReports();

    @Test
    void onlyChanges() {
        assertEquals(Collections.emptyList(), reports.next(PressedKeys.NONE));
        assertEquals(Collections.singletonList(W), reports.next(W));
        assertEquals(Collections.emptyList(), reports.next(W));
        assertEquals(Collections.singletonList(W_AND_D), reports.next(W_AND_D));
        assertEquals(Collections.singletonList(PressedKeys.NONE), reports.next(PressedKeys.NONE));
        assertEquals(PressedKeys.NONE, reports.held());
    }

    /** Pressed and released again between two ticks, or while the game hung. One block is one tap. */
    @Test
    void aShortTapIsNotLost() {
        reports.tap(1, 0);
        assertEquals(Arrays.asList(W, PressedKeys.NONE), reports.next(PressedKeys.NONE));
        assertEquals(Collections.emptyList(), reports.next(PressedKeys.NONE));
        reports.tap(0, -1);
        assertEquals(Arrays.asList(D, PressedKeys.NONE), reports.next(PressedKeys.NONE));
    }

    @Test
    void aTapWhileAnotherKeyIsHeld() {
        reports.next(W);
        reports.tap(0, -1);
        assertEquals(Arrays.asList(W_AND_D, W), reports.next(W));
    }

    /** It is still down at the end of the tick, so nothing was missed. */
    @Test
    void aHeldKeyIsNoTap() {
        reports.tap(1, 0);
        assertEquals(Collections.singletonList(W), reports.next(W));
        // Released and pressed again within one tick: the server goes on driving
        reports.tap(1, 0);
        assertEquals(Collections.emptyList(), reports.next(W));
    }

    @Test
    void tapsInAWindowDoNotCount() {
        reports.tap(1, 0);
        reports.forgetTaps();
        assertEquals(Collections.emptyList(), reports.next(PressedKeys.NONE));
    }

    /** The next ride begins without anything, even if W is still down. */
    @Test
    void afterGettingOff() {
        reports.next(W);
        reports.releaseAll();
        assertEquals(Collections.singletonList(W), reports.next(W));
    }
}
