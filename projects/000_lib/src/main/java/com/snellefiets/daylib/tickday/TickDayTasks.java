package com.snellefiets.daylib.tickday;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import net.minecraft.server.MinecraftServer;

import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.api.ITickDayTask;

/** All tasks the mods have registered. */
public final class TickDayTasks {

    static final class Entry {

        final String modId;
        final int priority;
        final ITickDayTask task;

        Entry(String modId, int priority, ITickDayTask task) {
            this.modId = Objects.requireNonNull(modId);
            this.priority = priority;
            this.task = Objects.requireNonNull(task);
        }

        boolean hasWork(MinecraftServer server) {
            try {
                return task.hasWork(server);
            } catch (Exception | LinkageError e) {
                DayLib.LOG.error("The Tick Day task of {} cannot say whether it has work", modId, e);
                return false;
            }
        }
    }

    /** Two tasks of the same mod with the same number stay in the order in which they were registered. */
    private static final Comparator<Entry> ORDER = Comparator.comparingInt((Entry entry) -> entry.priority)
        .thenComparing(entry -> entry.modId);

    private static final List<Entry> ALL = new ArrayList<>();

    private TickDayTasks() {}

    public static void add(String modId, int priority, ITickDayTask task) {
        add(ALL, new Entry(modId, priority, task));
    }

    static void add(List<Entry> list, Entry entry) {
        list.add(entry);
        list.sort(ORDER);
    }

    static List<Entry> all() {
        return Collections.unmodifiableList(ALL);
    }
}
