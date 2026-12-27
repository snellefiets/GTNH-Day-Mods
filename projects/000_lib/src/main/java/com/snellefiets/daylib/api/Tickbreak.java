package com.snellefiets.daylib.api;

import net.minecraft.server.MinecraftServer;

import com.snellefiets.daylib.tickbreak.TickbreakData;
import com.snellefiets.daylib.tickbreak.TickbreakTasks;

/**
 * Every 20 minutes of play the game stands still for a moment and the mods do what is due once a day. Only played ticks
 * count: sleeping, a paused game and a server without players do not bring it closer.
 */
public final class Tickbreak {

    /** Ticks from one Tickbreak to the next, as long as a day without sleeping. */
    public static final int LENGTH = 24_000;

    /** The players are warned this many ticks before. */
    public static final int WARNING = 600;

    /** For tasks that do not care when it is their turn. */
    public static final int DEFAULT_PRIORITY = 100;

    private Tickbreak() {}

    /** Like {@link #register(String, int, ITickbreakTask)} with {@link #DEFAULT_PRIORITY}. */
    public static void register(String modId, ITickbreakTask task) {
        register(modId, DEFAULT_PRIORITY, task);
    }

    /**
     * Call this in init, on client and server. Leave gaps between the numbers, so that others fit in between.
     *
     * @param modId    is named in the log if the task fails. With the same priority it decides, in alphabetical order
     * @param priority the lowest number comes first
     */
    public static void register(String modId, int priority, ITickbreakTask task) {
        TickbreakTasks.add(modId, priority, task);
    }

    /** Ticks until the next Tickbreak. Only on the server. */
    public static int ticksLeft() {
        MinecraftServer server = MinecraftServer.getServer();
        return server == null ? LENGTH : TickbreakData.of(server).clock.ticksLeft();
    }
}
