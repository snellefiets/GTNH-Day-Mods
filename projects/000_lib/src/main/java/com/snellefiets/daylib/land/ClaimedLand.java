package com.snellefiets.daylib.land;

import cpw.mods.fml.common.Loader;
import serverutils.data.ClaimedChunks;
import serverutils.lib.math.ChunkDimPos;

/** Land that players have claimed with ServerUtilities. */
public final class ClaimedLand {

    private static final boolean PRESENT = Loader.isModLoaded("serverutilities");

    private ClaimedLand() {}

    public static boolean isClaimed(int chunkX, int chunkZ, int dimension) {
        return PRESENT && Access.isClaimed(chunkX, chunkZ, dimension);
    }

    /** Only loaded if ServerUtilities is there. */
    private static final class Access {

        static boolean isClaimed(int chunkX, int chunkZ, int dimension) {
            return ClaimedChunks.isActive()
                && ClaimedChunks.instance.getChunkTeam(new ChunkDimPos(chunkX, chunkZ, dimension)) != null;
        }
    }
}
