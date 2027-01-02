package com.snellefiets.dayblocklabels.client;

import java.util.HashSet;
import java.util.Set;

import com.snellefiets.dayblocklabels.DayBlockLabels;

/** Writes what cannot be drawn to the log, each thing only once however often someone tries again. */
final class DrawingFaults {

    private static final Set<String> REPORTED = new HashSet<>();

    private DrawingFaults() {}

    static void report(String what, Throwable error) {
        if (REPORTED.add(what)) DayBlockLabels.LOG.warn("Cannot draw this: " + what, error);
    }
}
