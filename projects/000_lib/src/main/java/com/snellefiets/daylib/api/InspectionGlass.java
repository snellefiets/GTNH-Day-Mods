package com.snellefiets.daylib.api;

import com.snellefiets.daylib.glass.Inspectors;

/**
 * The Inspection Glass shows what a mod knows about a block: the most important things in a small box while looking at
 * it, everything after a right-click. One glass is enough for all mods, each of them explains its own blocks. It can
 * only be crafted if at least one mod does.
 */
public final class InspectionGlass {

    private InspectionGlass() {}

    /**
     * Call this in init, on client and server.
     *
     * @param modId is named in the log if the inspector fails. If several mods know the same block, they come in
     *              alphabetical order
     */
    public static void register(String modId, IInspector inspector) {
        Inspectors.add(modId, inspector);
    }
}
