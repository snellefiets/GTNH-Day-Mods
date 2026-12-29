package com.snellefiets.daylib.tickday;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.function.LongSupplier;

import net.minecraft.server.MinecraftServer;

import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.api.TickDayStep;

/** Lets all tasks of one Tick Day do their work, one after the other and a little in every tick. */
final class TickDayRun {

    /** Nobody wants to wait longer than this for a world to close. */
    static final long CLOSING_NANOS = 5_000_000_000L;

    private final MinecraftServer server;
    private final Deque<TickDayTasks.Entry> waiting;
    private final ITickDayReport report;
    private final LongSupplier nanoTime;
    /** {@code null}: the next one has not begun. */
    private TaskInProgress current;

    TickDayRun(MinecraftServer server, Collection<TickDayTasks.Entry> tasks, ITickDayReport report,
        LongSupplier nanoTime) {
        this.server = server;
        this.waiting = new ArrayDeque<>(tasks);
        this.report = report;
        this.nanoTime = nanoTime;
    }

    boolean isFinished() {
        return current == null && waiting.isEmpty();
    }

    /** Works on for one tick. */
    void work(TimeAccount account) {
        TickDayStep last = TickDayStep.MORE;
        while (last != TickDayStep.WAIT && !isFinished() && account.hasTime()) {
            long start = nanoTime.getAsLong();
            last = advance();
            account.spend(nanoTime.getAsLong() - start);
        }
    }

    /** There are no more ticks, so whoever has to wait for one is left out. */
    void finishBeforeSaving() {
        long start = nanoTime.getAsLong();
        while (!isFinished() && nanoTime.getAsLong() - start < CLOSING_NANOS) {
            if (advance() == TickDayStep.WAIT) leaveOut(current.modId());
        }
        if (current != null) leaveOut(current.modId());
        while (!waiting.isEmpty()) leaveOut(waiting.remove().modId);
    }

    private void leaveOut(String modId) {
        DayLib.LOG.warn("The world is being closed, so the Tick Day task of {} is not finished this time", modId);
        current = null;
    }

    private TickDayStep advance() {
        if (current == null) current = new TaskInProgress(waiting.remove(), nanoTime);
        TickDayStep step = current.advance(server);
        if (step == TickDayStep.DONE) {
            current.tell(report);
            current = null;
        }
        return step;
    }
}
