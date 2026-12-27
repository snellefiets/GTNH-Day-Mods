package com.snellefiets.daylib.tickbreak;

/** Notices once that a task has been working for unusually long. Pure arithmetic, it knows nothing about the game. */
final class PatienceWatch {

    static final long PATIENCE_MILLIS = 30_000;

    private final long start;
    private boolean reported;

    PatienceWatch(long start) {
        this.start = start;
    }

    boolean isReportDue(long now) {
        return !reported && now - start >= PATIENCE_MILLIS;
    }

    void markReported() {
        reported = true;
    }
}
