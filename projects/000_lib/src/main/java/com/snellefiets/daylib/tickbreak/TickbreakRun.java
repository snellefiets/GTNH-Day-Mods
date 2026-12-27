package com.snellefiets.daylib.tickbreak;

import java.util.List;
import java.util.function.LongSupplier;

import net.minecraft.server.MinecraftServer;

import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.api.ITickbreakWork;

/** Lets all tasks do their work, one after the other. */
final class TickbreakRun {

    private final MinecraftServer server;
    private final List<TickbreakTasks.Entry> tasks;
    /** {@code null}: the players see nothing of it. */
    private final TickbreakHold hold;
    private final long windowMillis;
    private final LongSupplier now;

    TickbreakRun(MinecraftServer server, List<TickbreakTasks.Entry> tasks, TickbreakHold hold, long windowMillis,
        LongSupplier now) {
        this.server = server;
        this.tasks = tasks;
        this.hold = hold;
        this.windowMillis = windowMillis;
        this.now = now;
    }

    void run() {
        if (hold == null) {
            for (TickbreakTasks.Entry entry : tasks) runSafely(entry);
            return;
        }
        long start = now.getAsLong();
        try {
            hold.begin(TickbreakProgress.of(firstToShow().task, 0, 0));
            for (TickbreakTasks.Entry entry : tasks) {
                long shownAt = now.getAsLong();
                // Otherwise only the last of several quick tasks could be seen
                if (runSafely(entry)) restUntil(shownAt + windowMillis / tasks.size());
            }
            restUntil(start + windowMillis);
        } finally {
            hold.end();
        }
    }

    private TickbreakTasks.Entry firstToShow() {
        for (TickbreakTasks.Entry entry : tasks) if (entry.hasWork(server)) return entry;
        return tasks.get(0);
    }

    /** @return whether the players saw something of it */
    private boolean runSafely(TickbreakTasks.Entry entry) {
        boolean visible = false;
        try {
            ITickbreakWork work = entry.task.begin(server);
            if (work == null) return false;
            visible = hold != null && work.total() > 0;
            workUntilFinished(entry, work, visible ? hold : null);
            if (visible) hold.show(TickbreakProgress.of(entry.task, work.done(), work.total()));
        } catch (Exception | LinkageError e) {
            DayLib.LOG.error("The Tickbreak task of {} failed, the others go on", entry.modId, e);
        }
        return visible;
    }

    /** @param window {@code null}: the players see nothing of this task */
    private void workUntilFinished(TickbreakTasks.Entry entry, ITickbreakWork work, TickbreakHold window) {
        PatienceWatch watch = new PatienceWatch(now.getAsLong());
        do {
            if (window != null) window.show(TickbreakProgress.of(entry.task, work.done(), work.total()));
            if (watch.isReportDue(now.getAsLong())) {
                watch.markReported();
                reportLongWork(entry, work);
            }
        } while (!work.step());
    }

    /** The task goes on: half finished work can do more harm than a long wait. */
    private static void reportLongWork(TickbreakTasks.Entry entry, ITickbreakWork work) {
        DayLib.LOG.warn(
            "The Tickbreak task of {} has been working for {} seconds and is not finished yet, {} of {} done",
            entry.modId,
            PatienceWatch.PATIENCE_MILLIS / 1000,
            work.done(),
            work.total());
    }

    private void restUntil(long time) {
        long left = time - now.getAsLong();
        if (left > 0) hold.rest(left);
    }
}
