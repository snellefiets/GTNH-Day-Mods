package com.snellefiets.dayioplug.device;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class CrashGuardTest {

    private final AtomicInteger lookups = new AtomicInteger();
    private final CrashGuard guard = new CrashGuard(() -> "model " + lookups.incrementAndGet());

    @Test
    void answerIsPassedOn() {
        assertEquals("yes", guard.ask("no", () -> "yes"));
        assertEquals(0, lookups.get());
    }

    @Test
    void crashGivesTheFallback() {
        assertEquals("no", guard.ask("no", () -> { throw new IllegalStateException(); }));
        assertEquals("no", guard.ask("no", () -> { throw new NoSuchMethodError(); }));
        assertEquals(0, guard.ask(0, CrashGuardTest::endless));
    }

    private static int endless() {
        return endless() + 1;
    }

    /** Out of memory or a stopped thread is not the fault of the device. */
    @Test
    void otherErrorsAreNotHidden() {
        assertThrows(OutOfMemoryError.class, () -> guard.ask(0, () -> { throw new OutOfMemoryError(); }));
    }

    /** Looking up the model is slow, and a crashing device is asked again all the time. */
    @Test
    void modelIsOnlyLookedUpForTheFirstCrash() {
        for (int i = 0; i < 100; i++) guard.ask(0, () -> { throw new IllegalStateException(); });
        assertEquals(1, lookups.get());
    }

    @Test
    void logNamesThePlaceInTheForeignMod() {
        StackTraceElement java = new StackTraceElement("java.util.ArrayList", "get", "ArrayList.java", 427);
        StackTraceElement check = new StackTraceElement("jdk.internal.util.Preconditions", "check", null, -1);
        StackTraceElement mod = new StackTraceElement("some.mod.Machine", "canInsertItem", "Machine.java", 12);
        assertEquals(
            "at some.mod.Machine.canInsertItem(Machine.java:12)",
            CrashGuard.origin(new StackTraceElement[] { check, java, mod }));
        assertEquals("", CrashGuard.origin(new StackTraceElement[0]));
    }
}
