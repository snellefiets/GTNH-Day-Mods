package com.snellefiets.daycraftingstation.storage;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.snellefiets.daycraftingstation.DayCraftingStation;

/** Errors of other mods. Each one gets a single line per start, otherwise every opened window would add more. */
public final class ErrorLog {

    private static final Set<String> SEEN = ConcurrentHashMap.newKeySet();

    private ErrorLog() {}

    /** @param culprit the block or class that failed */
    public static void once(String problem, String culprit, Throwable error) {
        if (SEEN.add(problem + culprit)) DayCraftingStation.LOG.warn("{}: {}", problem, culprit, error);
    }
}
