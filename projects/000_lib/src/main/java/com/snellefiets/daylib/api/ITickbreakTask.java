package com.snellefiets.daylib.api;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;

/** Something a mod does in every {@link Tickbreak}. All functions are called on the server thread. */
public interface ITickbreakTask {

    /** Language key of the line in the window, for example "Plants are drinking". */
    String text();

    /** Language key of the line with the numbers, for example "%s of %s plants". */
    String countText();

    /** The picture in the window, twice as wide as high. It is shown at 256 x 128. */
    ResourceLocation image();

    /**
     * Whether the players should be warned and see the window. Asked {@link Tickbreak#WARNING} ticks before. If no task
     * says yes, the work is still done, just without the window.
     */
    boolean hasWork(MinecraftServer server);

    /** @return the work of this Tickbreak, or {@code null} if there is none */
    ITickbreakWork begin(MinecraftServer server);
}
