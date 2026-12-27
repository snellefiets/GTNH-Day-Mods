package com.snellefiets.daylib.tickbreak;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PatienceWatchTest {

    private static final long START = 5000;

    private final PatienceWatch watch = new PatienceWatch(START);

    @Test
    void reportIsDueAfterThirtySeconds() {
        assertFalse(watch.isReportDue(START));
        assertFalse(watch.isReportDue(START + 29_999));
        assertTrue(watch.isReportDue(START + 30_000));
    }

    @Test
    void reportIsDueOnlyOnce() {
        assertTrue(watch.isReportDue(START + 30_000));
        watch.markReported();
        assertFalse(watch.isReportDue(START + 90_000));
    }
}
