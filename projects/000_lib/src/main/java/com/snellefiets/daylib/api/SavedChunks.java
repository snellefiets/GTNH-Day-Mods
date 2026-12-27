package com.snellefiets.daylib.api;

import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.common.DimensionManager;

/**
 * Loads chunks that nobody is near and hands them back. New land is never created. Minecraft does not unload such a
 * chunk by itself, so whoever loads one has to {@link #release} it. Only on the server.
 */
public final class SavedChunks {

    /** Minecraft keeps everything loaded up to this many blocks around the spawn. */
    private static final int SPAWN_RADIUS = 128;
    private static final int CHUNK_CENTER = 8;

    private SavedChunks() {}

    public static boolean isLoaded(World world, ChunkCoordIntPair chunk) {
        return world.getChunkProvider()
            .chunkExists(chunk.chunkXPos, chunk.chunkZPos);
    }

    /**
     * Another mod could store the world in a way in which nobody can ask whether a chunk exists. Then only the loaded
     * ones count as existing.
     */
    public static boolean canAskFor(WorldServer world) {
        return world.theChunkProviderServer.currentChunkLoader instanceof AnvilChunkLoader;
    }

    /** Is it loaded for longer? One that somebody only loaded for a moment is gone again shortly after. */
    public static boolean staysLoaded(WorldServer world, ChunkCoordIntPair chunk) {
        return isLoaded(world, chunk) && (isNeeded(world, chunk) || isAtSpawn(world, chunk));
    }

    /** Is there already land, no matter whether it is loaded? */
    public static boolean exists(WorldServer world, ChunkCoordIntPair chunk) {
        return isLoaded(world, chunk)
            || world.theChunkProviderServer.currentChunkLoader instanceof AnvilChunkLoader files
                && files.chunkExists(world, chunk.chunkXPos, chunk.chunkZPos);
    }

    /** @return whether it is loaded now. If not, there is no such chunk yet */
    public static boolean load(WorldServer world, ChunkCoordIntPair chunk) {
        if (isLoaded(world, chunk)) return true;
        if (!exists(world, chunk)) return false;
        world.theChunkProviderServer.loadChunk(chunk.chunkXPos, chunk.chunkZPos);
        return true;
    }

    /**
     * Registers it for unloading if no player sees it and no chunk ticket holds it.
     *
     * @return false if somebody needs it, or if it is not loaded at all
     */
    public static boolean release(WorldServer world, ChunkCoordIntPair chunk) {
        if (!isLoaded(world, chunk) || isNeeded(world, chunk)) return false;
        ChunkProviderServer provider = world.theChunkProviderServer;
        provider.unloadChunksIfNotNearSpawn(chunk.chunkXPos, chunk.chunkZPos);
        return true;
    }

    /** The same rule as in {@link ChunkProviderServer#unloadChunksIfNotNearSpawn}. */
    private static boolean isAtSpawn(WorldServer world, ChunkCoordIntPair chunk) {
        if (!world.provider.canRespawnHere() || !DimensionManager.shouldLoadSpawn(world.provider.dimensionId)) {
            return false;
        }
        ChunkCoordinates spawn = world.getSpawnPoint();
        int x = (chunk.chunkXPos << 4) + CHUNK_CENTER - spawn.posX;
        int z = (chunk.chunkZPos << 4) + CHUNK_CENTER - spawn.posZ;
        return Math.abs(x) <= SPAWN_RADIUS && Math.abs(z) <= SPAWN_RADIUS;
    }

    private static boolean isNeeded(WorldServer world, ChunkCoordIntPair chunk) {
        // func_152621_a: is a player close enough to see it?
        return world.getPersistentChunks()
            .containsKey(chunk)
            || world.getPlayerManager()
                .func_152621_a(chunk.chunkXPos, chunk.chunkZPos);
    }
}
