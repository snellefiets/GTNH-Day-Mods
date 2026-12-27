package com.snellefiets.daylift.track;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.snellefiets.daylib.api.SavedChunks;

/**
 * Loads for a moment what is missing for a look at the whole track. Minecraft does not release such chunks by itself.
 * Only on the server.
 */
public final class Chunks {

    private static final int WIDTH_BITS = 4;

    private final WorldServer world;
    private final Set<ChunkCoordIntPair> loaded = new HashSet<>();

    public Chunks(World world) {
        this.world = (WorldServer) world;
    }

    public static ChunkCoordIntPair of(BlockPos pos) {
        return new ChunkCoordIntPair(pos.x >> WIDTH_BITS, pos.z >> WIDTH_BITS);
    }

    public static Set<ChunkCoordIntPair> of(Iterable<BlockPos> positions) {
        Set<ChunkCoordIntPair> chunks = new HashSet<>();
        for (BlockPos pos : positions) chunks.add(of(pos));
        return chunks;
    }

    public static boolean isLoaded(World world, BlockPos pos) {
        return SavedChunks.isLoaded(world, of(pos));
    }

    /** @return false if it does not exist yet at all. No new terrain is generated for this */
    public boolean load(ChunkCoordIntPair chunk) {
        if (SavedChunks.isLoaded(world, chunk)) return true;
        if (!SavedChunks.load(world, chunk)) return false;
        loaded.add(chunk);
        return true;
    }

    /** Everything that was loaded here and that nobody else needs by now. */
    public void release() {
        for (ChunkCoordIntPair chunk : loaded) SavedChunks.release(world, chunk);
        loaded.clear();
    }
}
