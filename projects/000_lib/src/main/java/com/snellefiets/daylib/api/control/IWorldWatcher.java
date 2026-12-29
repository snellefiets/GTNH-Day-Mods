package com.snellefiets.daylib.api.control;

import java.util.Map;

/** Whoever watches the world. Only called on the server, in its tick. */
public interface IWorldWatcher {

    /**
     * @param event one of {@link IWorldPart#events}
     * @param thing whom it happened to, {@code null} for nobody in particular
     */
    void happened(String modId, String event, String thing, Map<String, Object> data);
}
