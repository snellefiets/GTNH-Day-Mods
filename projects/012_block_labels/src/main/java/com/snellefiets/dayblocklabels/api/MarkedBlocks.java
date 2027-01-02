package com.snellefiets.dayblocklabels.api;

import java.util.Collections;
import java.util.List;

import net.minecraft.world.World;

import com.snellefiets.dayblocklabels.label.MarkedKeeper;

/**
 * All blocks with a name, labels or tags, one list for each dimension. It includes blocks in parts that are not
 * loaded, as they were last seen there. Only the server knows it, call it from the server thread.
 */
public final class MarkedBlocks {

    private MarkedBlocks() {}

    /** @return cannot be changed and does not change later, ask again after a change. Empty on the client */
    public static List<Marked> in(World world) {
        return world.isRemote ? Collections.emptyList()
            : MarkedKeeper.upToDate(world)
                .all();
    }

    /**
     * @return a number that rises with every change of the list, so nobody has to compare. It only counts for this
     *         {@code world} object, after loading it starts again. 0 on the client
     */
    public static long version(World world) {
        return world.isRemote ? 0
            : MarkedKeeper.upToDate(world)
                .version();
    }
}
