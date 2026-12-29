package com.snellefiets.daylib.tickday;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PatienceWatchTest {

    private static final long SECOND = 1_000_000_000;

    private final PatienceWatch watch = new PatienceWatch();

    @Test
    void reportIsDueAfterThirtySecondsOfWork() {
        assertFalse(watch.isReportDue(0));
        assertFalse(watch.isReportDue(30 * SECOND - 1));
        assertTrue(watch.isReportDue(30 * SECOND));
    }

    @Test
    void reportIsDueOnlyOnce() {
        assertTrue(watch.isReportDue(30 * SECOND));
        watch.markReported();
        assertFalse(watch.isReportDue(90 * SECOND));
    }
}
