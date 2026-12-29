package com.snellefiets.daylib.api;

import net.minecraft.server.MinecraftServer;

/** Something a mod does on every {@link TickDay}. All functions are called on the server thread. */
public interface ITickDayTask {

    /**
     * Whether the players should be warned. Asked {@link TickDay#WARNING} ticks before. If no task says yes, there is
     * no warning, but the work is still done.
     */
    boolean hasWork(MinecraftServer server);

    /** @return the work of this Tick Day, or {@code null} if there is none */
    ITickDayWork begin(MinecraftServer server);
}
