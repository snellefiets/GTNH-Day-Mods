package com.snellefiets.daylift.track;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.snellefiets.daylib.api.SavedChunks;

/** All platforms of a world, also those whose chunk is not loaded right now. */
public final class Platforms {

    private final World world;
    private final DistantPlatforms distant;

    Platforms(World world) {
        this.world = world;
        distant = new DistantPlatforms(chunk -> SavedChunks.isLoaded(world, chunk));
    }

    void chunkUnloaded(Chunk chunk) {
        Map<UUID, StopPoint> present = new HashMap<>();
        for (List<?> section : chunk.entityLists) {
            for (Object entity : section) {
                if (entity instanceof ITrackPlatform platform) remember((Entity) entity, platform, present);
            }
        }
        distant.chunkUnloaded(chunk.getChunkCoordIntPair(), present);
    }

    private static void remember(Entity entity, ITrackPlatform platform, Map<UUID, StopPoint> present) {
        if (!entity.isDead) present.put(entity.getUniqueID(), platform.lastStop());
    }

    public List<ITrackPlatform> loaded(Track track) {
        List<ITrackPlatform> found = new ArrayList<>();
        for (Entity entity : world.loadedEntityList) {
            if (entity instanceof ITrackPlatform platform && !entity.isDead && track.has(platform.lastStop())) {
                found.add(platform);
            }
        }
        return found;
    }

    public int count(Track track) {
        // While unloading, one is still in both lists for one tick
        Set<UUID> all = distant.on(track);
        for (ITrackPlatform platform : loaded(track)) all.add(((Entity) platform).getUniqueID());
        return all.size();
    }

    /** Loads the chunks of the distant ones, after that they are with the loaded ones. */
    public void fetch(Track track, Chunks temporaryChunks) {
        for (ChunkCoordIntPair chunk : distant.chunksWithOneOn(track)) temporaryChunks.load(chunk);
    }
}
