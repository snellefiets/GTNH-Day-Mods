package com.snellefiets.daylib.api;

import java.util.function.Predicate;

import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;

import com.snellefiets.daylib.land.ClaimedLand;

/** Tells whether somebody already uses a piece of land. Only on the server. */
public final class BuiltLand {

    private BuiltLand() {}

    /**
     * Is there a chest, a machine or anything else with something in it? Only looks at what is loaded. Whoever wants to
     * know about more loads it first with {@link SavedChunks#load}.
     *
     * @param own these do not count, for example the chests of your own mod
     */
    public static boolean isBuiltWithin(WorldServer world, BlockArea area, Predicate<TileEntity> own) {
        return isBuiltWithin(world.theChunkProviderServer, area, own);
    }

    static boolean isBuiltWithin(IChunkProvider chunks, BlockArea area, Predicate<TileEntity> own) {
        for (int chunkX = area.minX >> 4; chunkX <= area.maxX >> 4; chunkX++) {
            for (int chunkZ = area.minZ >> 4; chunkZ <= area.maxZ >> 4; chunkZ++) {
                if (!chunks.chunkExists(chunkX, chunkZ)) continue;
                if (isBuiltIn(chunks.provideChunk(chunkX, chunkZ), area, own)) return true;
            }
        }
        return false;
    }

    private static boolean isBuiltIn(Chunk chunk, BlockArea area, Predicate<TileEntity> own) {
        for (Object o : chunk.chunkTileEntityMap.values()) {
            TileEntity tile = (TileEntity) o;
            if (tile instanceof IInventory && area.contains(tile.xCoord, tile.zCoord) && !own.test(tile)) return true;
        }
        return false;
    }

    /** Has a team claimed any chunk that touches this area? Without ServerUtilities nothing is claimed. */
    public static boolean isClaimed(World world, BlockArea area) {
        for (int chunkX = area.minX >> 4; chunkX <= area.maxX >> 4; chunkX++) {
            for (int chunkZ = area.minZ >> 4; chunkZ <= area.maxZ >> 4; chunkZ++) {
                if (ClaimedLand.isClaimed(chunkX, chunkZ, world.provider.dimensionId)) return true;
            }
        }
        return false;
    }
}
