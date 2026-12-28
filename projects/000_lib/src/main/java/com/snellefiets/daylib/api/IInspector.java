package com.snellefiets.daylib.api;

import net.minecraft.world.World;

/** What a mod has to say about its blocks, see {@link InspectionGlass}. */
public interface IInspector {

    /** Language key of what this is about, for example "Crops". The tooltip of the glass lists it. */
    String topic();

    /**
     * Is there something to say about this block? Asked on both sides, on the client in every frame, so it has to be
     * quick and must not need anything that only the server knows.
     */
    boolean knows(World world, int x, int y, int z);

    /**
     * Only called on the server and only for blocks it {@link #knows}, twice a second while somebody is looking.
     *
     * @return {@code null} if there is nothing to say after all
     */
    Inspection inspect(World world, int x, int y, int z);
}
