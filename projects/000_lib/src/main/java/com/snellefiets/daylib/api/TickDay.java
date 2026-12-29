package com.snellefiets.daylib.api;

import net.minecraft.server.MinecraftServer;

import com.snellefiets.daylib.tickday.TickDayData;
import com.snellefiets.daylib.tickday.TickDayTasks;

/**
 * A day of {@link #LENGTH} ticks that somebody has really played: sleeping, a paused game and a server without players
 * do not bring the next one closer. When it begins, the mods do what is due once a day. They do it a little in every
 * tick, while the game goes on.
 */
public final class TickDay {

    /** Ticks from one Tick Day to the next. */
    public static final int LENGTH = 24_000;

    /** The players are warned this many ticks before. */
    public static final int WARNING = 600;

    /** For tasks that do not care when it is their turn. */
    public static final int DEFAULT_PRIORITY = 100;

    private TickDay() {}

    /** Like {@link #register(String, int, ITickDayTask)} with {@link #DEFAULT_PRIORITY}. */
    public static void register(String modId, ITickDayTask task) {
        register(modId, DEFAULT_PRIORITY, task);
    }

    /**
     * Call this in init, on client and server. Leave gaps between the numbers, so that others fit in between.
     *
     * @param modId    is named in the log if the task fails. With the same priority it decides, in alphabetical order
     * @param priority the lowest number comes first
     */
    public static void register(String modId, int priority, ITickDayTask task) {
        TickDayTasks.add(modId, priority, task);
    }

    /** Ticks until the next Tick Day. Only on the server. */
    public static int ticksLeft() {
        MinecraftServer server = MinecraftServer.getServer();
        return server == null ? LENGTH : TickDayData.of(server).clock.ticksLeft();
    }
}
