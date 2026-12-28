package com.snellefiets.daywaterflows.flow;

import java.util.function.Consumer;
import java.util.function.Predicate;

import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.chunk.Chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

/** The chunks that are loaded right now, by their place. Never loads one. */
public final class LoadedChunks {

    private final Long2ObjectOpenHashMap<ChunkData> chunks = new Long2ObjectOpenHashMap<>();
    /** Almost every question is about the same chunk as the one before. */
    private ChunkData last;

    public void add(ChunkData added) {
        chunks.put(key(added.chunk.xPosition, added.chunk.zPosition), added);
        last = null;
    }

    /** {@code null} if it was not there. */
    public ChunkData remove(Chunk gone) {
        last = null;
        return chunks.remove(key(gone.xPosition, gone.zPosition));
    }

    /** {@code null} if the chunk is not loaded. */
    public ChunkData at(int chunkX, int chunkZ) {
        if (last != null && last.chunk.xPosition == chunkX && last.chunk.zPosition == chunkZ) {
            return last;
        }
        ChunkData found = chunks.get(key(chunkX, chunkZ));
        if (found != null) {
            last = found;
        }
        return found;
    }

    /** While someone goes through them, they must not change anything in the world. */
    public Iterable<ChunkData> all() {
        return chunks.values();
    }

    /** This chunk and all others up to this many rings around it, as far as they are loaded. */
    public void forEachAround(int chunkX, int chunkZ, int rings, Consumer<ChunkData> action) {
        for (int x = chunkX - rings; x <= chunkX + rings; x++) {
            for (int z = chunkZ - rings; z <= chunkZ + rings; z++) {
                ChunkData there = at(x, z);
                if (there != null) {
                    action.accept(there);
                }
            }
        }
    }

    /** Are all of them loaded, and does this hold for each? */
    public boolean allAround(ChunkData middle, int rings, Predicate<ChunkData> condition) {
        for (int x = middle.chunk.xPosition - rings; x <= middle.chunk.xPosition + rings; x++) {
            for (int z = middle.chunk.zPosition - rings; z <= middle.chunk.zPosition + rings; z++) {
                ChunkData there = at(x, z);
                if (there == null || !condition.test(there)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Is everything around loaded and fully generated? Minecraft only places lakes, springs and trees once the
     * neighbors are there, and Hodgepodge spreads that over several ticks. Structures of other mods reach far into
     * finished chunks while doing so. Loose sand only slides down after that.
     */
    public boolean areGenerated(ChunkData middle, int rings) {
        return allAround(middle, rings, neighbor -> neighbor.chunk.isTerrainPopulated);
    }

    private static long key(int chunkX, int chunkZ) {
        return ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkZ);
    }
}
