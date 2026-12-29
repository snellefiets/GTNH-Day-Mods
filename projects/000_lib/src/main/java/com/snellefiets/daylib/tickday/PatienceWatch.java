package com.snellefiets.daylib.tickday;

/** Notices once that a task has been working for unusually long. Pure arithmetic, it knows nothing about the game. */
final class PatienceWatch {

    static final long PATIENCE_SECONDS = 30;
    private static final long PATIENCE_NANOS = PATIENCE_SECONDS * 1_000_000_000;

    private boolean reported;

    /** @param workNanos the time spent working so far */
    boolean isReportDue(long workNanos) {
        return !reported && workNanos >= PATIENCE_NANOS;
    }

    void markReported() {
        reported = true;
    }
}
