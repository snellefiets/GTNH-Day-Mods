package com.snellefiets.dayioplug.device;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import com.snellefiets.dayioplug.DayIoPlug;

/**
 * Keeps the world running when a foreign device crashes on a question. The log names every model once, otherwise nobody
 * could tell why the plug does not get along with it.
 */
final class CrashGuard {

    private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();

    private final Supplier<String> model;
    private boolean isReported;

    /** @param model only looked up when something crashes */
    CrashGuard(Supplier<String> model) {
        this.model = model;
    }

    /** @param fallback the answer if the device crashes */
    <T> T ask(T fallback, Supplier<T> question) {
        try {
            return question.get();
        } catch (RuntimeException | LinkageError | StackOverflowError error) {
            report(error);
            return fallback;
        }
    }

    void report(Throwable error) {
        if (isReported) return;
        isReported = true;
        String name = model.get();
        if (REPORTED.add(name)) {
            DayIoPlug.LOG.warn(
                "{} crashes when the IO-Plug asks it something: {} {}",
                name,
                error,
                origin(error.getStackTrace()));
        }
    }

    /**
     * The place in the foreign mod. The full trace of an endless recursion would be a thousand lines long, and the
     * first
     * line is often only somewhere in Java. Java leaves out the trace if the same crash comes up very often.
     */
    static String origin(StackTraceElement[] trace) {
        for (StackTraceElement line : trace) {
            String name = line.getClassName();
            if (!name.startsWith("java.") && !name.startsWith("jdk.")) return "at " + line;
        }
        return "";
    }

    /** The next world starts with an empty list. */
    static void clear() {
        REPORTED.clear();
    }
}
