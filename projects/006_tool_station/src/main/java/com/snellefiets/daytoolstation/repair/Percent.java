package com.snellefiets.daytoolstation.repair;

/** Durability in percent. */
final class Percent {

    private Percent() {}

    /** Rounded down: it is only 100 if really nothing is missing. */
    static int left(long missing, long total) {
        return total <= 0 ? 100 : (int) Math.max(0, (total - missing) * 100 / total);
    }
}
