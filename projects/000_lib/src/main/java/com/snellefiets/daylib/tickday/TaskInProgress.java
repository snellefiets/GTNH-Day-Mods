package com.snellefiets.daylib.tickday;

import java.util.function.LongSupplier;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.IChatComponent;

import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.api.ITickDayWork;
import com.snellefiets.daylib.api.TickDay;
import com.snellefiets.daylib.api.TickDayStep;

/** One task on one Tick Day. Whatever goes wrong in it ends up in the log and ends the task. */
final class TaskInProgress {

    private final TickDayTasks.Entry entry;
    private final LongSupplier nanoTime;
    private final PatienceWatch watch = new PatienceWatch();
    private boolean begun;
    /** {@code null}: not begun, nothing to do or failed. */
    private ITickDayWork work;
    private long workNanos;
    private int waits;

    TaskInProgress(TickDayTasks.Entry entry, LongSupplier nanoTime) {
        this.entry = entry;
        this.nanoTime = nanoTime;
    }

    String modId() {
        return entry.modId;
    }

    /** Begins the first time, then one step per call. */
    TickDayStep advance(MinecraftServer server) {
        long start = nanoTime.getAsLong();
        TickDayStep step;
        try {
            step = begun ? work.step() : begin(server);
        } catch (Exception | LinkageError e) {
            step = failed(e);
        }
        workNanos += nanoTime.getAsLong() - start;
        reportLongWork();
        return step == TickDayStep.WAIT && ++waits >= TickDay.LENGTH ? giveUp() : step;
    }

    private TickDayStep begin(MinecraftServer server) {
        begun = true;
        work = entry.task.begin(server);
        return work == null ? TickDayStep.DONE : TickDayStep.MORE;
    }

    void tell(ITickDayReport report) {
        if (work == null) return;
        try {
            IChatComponent result = work.result();
            if (result != null) report.finished(result, workNanos);
        } catch (Exception | LinkageError e) {
            failed(e);
        }
    }

    private TickDayStep failed(Throwable e) {
        DayLib.LOG.error("The Tick Day task of {} failed, the others go on", entry.modId, e);
        work = null;
        return TickDayStep.DONE;
    }

    private TickDayStep giveUp() {
        DayLib.LOG.error("The Tick Day task of {} has been waiting for {} ticks and is given up", entry.modId, waits);
        work = null;
        return TickDayStep.DONE;
    }

    /** The task goes on: half finished work can do more harm than long work. */
    private void reportLongWork() {
        if (!watch.isReportDue(workNanos)) return;
        watch.markReported();
        DayLib.LOG.warn(
            "The Tick Day task of {} has been working for {} seconds and is not finished yet",
            entry.modId,
            PatienceWatch.PATIENCE_SECONDS);
    }
}
