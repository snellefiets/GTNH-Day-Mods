package com.snellefiets.daylib.api.control;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

import com.snellefiets.daylib.api.service.ServiceMessages;

/**
 * Where mods and those who watch and steer them meet. Every mod brings its own part of the world, whoever steers needs
 * no mod in particular. Without anybody who watches nothing happens here.
 */
public final class WorldControl {

    private static final Map<String, IWorldPart> PARTS = new TreeMap<>();
    private static IWorldWatcher watcher;

    private WorldControl() {}

    /** Call this in init, on client and server. */
    public static void register(String modId, IWorldPart part) {
        PARTS.put(modId, part);
    }

    /** By the id of their mod, in alphabetical order. */
    public static Map<String, IWorldPart> parts() {
        return Collections.unmodifiableMap(PARTS);
    }

    /** @param watcher {@code null} if nobody does any more */
    public static void watch(IWorldWatcher watcher) {
        WorldControl.watcher = watcher;
    }

    /** Is it worth the effort to find out what happens? */
    public static boolean isWatched() {
        return watcher != null;
    }

    /**
     * Something has happened. Only on the server, in its tick.
     *
     * @param event          one of {@link IWorldPart#events}
     * @param thing          whom it happened to, {@code null} for nobody in particular
     * @param namesAndValues more about it, names and values in turn
     */
    public static void tell(String modId, String event, String thing, Object... namesAndValues) {
        if (watcher == null) return;
        watcher.happened(modId, event, thing, ServiceMessages.of(namesAndValues));
    }
}
