package com.snellefiets.daylib.tickbreak;

import java.lang.reflect.Field;

import net.minecraft.server.MinecraftServer;

import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * After a long tick the server tries to catch up. It skips everything above 2 seconds, but only if it has not done so
 * within the last 15 seconds.
 */
public final class ServerLoop {

    private static final Field LAST_WARNING = ReflectionHelper
        .findField(MinecraftServer.class, "timeOfLastWarning", "field_71299_R");

    private ServerLoop() {}

    /** At most 2 seconds are caught up, whatever happened before. */
    static void limitCatchingUp(MinecraftServer server) {
        setLastWarning(server, 0);
    }

    /** All missed ticks run, without a warning in the log. For a server that is paused, where a tick does nothing. */
    public static void allowCatchingUp(MinecraftServer server) {
        setLastWarning(server, MinecraftServer.getSystemTimeMillis());
    }

    private static void setLastWarning(MinecraftServer server, long time) {
        try {
            LAST_WARNING.setLong(server, time);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** @return false if the server is being stopped, then nobody should wait any longer */
    public static boolean sleep(MinecraftServer server, long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread()
                .interrupt();
            return false;
        }
        return server.isServerRunning();
    }
}
