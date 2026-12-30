package com.snellefiets.daylift.track;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylib.api.SavedChunks;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Knows, per world, all tracks that were asked for before. A found one stays remembered until something about it
 * changes. Nothing is saved, after a restart it is searched once again. Only on the server.
 */
public final class TrackMap {

    /** A platform this close to a changed part can depend on it. */
    private static final int RADIUS = 3;
    private static final Map<World, TrackMap> MAPS = new HashMap<>();

    private final World world;
    private final Map<BlockPos, Track> tracks = new HashMap<>();
    private final Sightings sightings;
    private final Platforms platforms;

    private TrackMap(World world) {
        this.world = world;
        sightings = new Sightings(new LoadedSpots(world));
        platforms = new Platforms(world);
    }

    public static TrackMap of(World world) {
        return MAPS.computeIfAbsent(world, TrackMap::new);
    }

    private static final class LoadedSpots implements Sightings.Source {

        private final World world;

        private LoadedSpots(World world) {
            this.world = world;
        }

        @Override
        public boolean isLoaded(ChunkCoordIntPair chunk) {
            return SavedChunks.isLoaded(world, chunk);
        }

        @Override
        public Sighting look(BlockPos pos) {
            return Sighting.at(world, pos);
        }
    }

    /** Reports what the maps have to know. */
    public static final class Events {

        @SubscribeEvent
        public void worldUnloaded(WorldEvent.Unload event) {
            MAPS.remove(event.world);
        }

        @SubscribeEvent
        public void chunkUnloaded(ChunkEvent.Unload event) {
            TrackMap map = MAPS.get(event.world);
            if (map == null) return;
            map.platforms.chunkUnloaded(event.getChunk());
            map.sightings.lookAgain(
                event.getChunk()
                    .getChunkCoordIntPair());
        }
    }

    // region Searching

    /** The track at this spot, null if there is no part. */
    public Track at(BlockPos pos) {
        Track track = tracks.get(pos);
        return track == null || track.isOutdated() ? searchAgain(pos) : track;
    }

    /** Every track with a button at most this far from the spot, as far as the chunks there are loaded. */
    public List<Track> near(BlockPos spot, int radius) {
        List<Track> found = new ArrayList<>();
        for (BlockPos button : buttonsNear(spot, radius)) {
            Track track = at(button);
            if (track != null && !found.contains(track)) found.add(track);
        }
        return found;
    }

    private List<BlockPos> buttonsNear(BlockPos spot, int radius) {
        List<BlockPos> found = new ArrayList<>();
        for (int x = spot.x - radius >> 4; x <= spot.x + radius >> 4; x++) {
            for (int z = spot.z - radius >> 4; z <= spot.z + radius >> 4; z++) {
                boolean isThere = world.getChunkProvider()
                    .chunkExists(x, z);
                if (isThere) addButtons(world.getChunkFromChunkCoords(x, z), spot, radius, found);
            }
        }
        return found;
    }

    private static void addButtons(Chunk chunk, BlockPos spot, int radius, List<BlockPos> found) {
        for (Object value : chunk.chunkTileEntityMap.values()) {
            if (!(value instanceof ICallButton)) continue;
            TileEntity tile = (TileEntity) value;
            if (tile.getDistanceFrom(spot.x + 0.5, spot.y + 0.5, spot.z + 0.5) <= (double) radius * radius) {
                found.add(new BlockPos(tile.xCoord, tile.yCoord, tile.zCoord));
            }
        }
    }

    /** Searches the track at this spot, even if it is known. What was never seen before gets loaded for a moment. */
    public Track searchAgain(BlockPos pos) {
        Chunks temporaryChunks = new Chunks(world);
        Track track = Track.find(pos, spot -> sightings.at(spot, temporaryChunks::load).part);
        if (track == null) {
            tracks.remove(pos);
        } else {
            remember(track);
            // While everything is loaded, also look at the power units right away
            for (BlockPos spot : track.powerUnitSpots()) sightings.at(spot, temporaryChunks::load);
        }
        temporaryChunks.release();
        return track;
    }

    private void remember(Track track) {
        for (BlockPos pos : track.positions()) {
            Track old = tracks.put(pos, track);
            if (old != null) old.forget();
        }
    }

    /** A part was placed, removed or turned here. The new state is already in the world. */
    public static void changed(World world, int x, int y, int z) {
        // NEI builds a small world of its own for its 3D model, blocks are placed there too
        if (!(world instanceof WorldServer)) return;
        BlockPos pos = new BlockPos(x, y, z);
        TrackMap map = of(world);
        map.forget(pos);
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) map.forget(pos.plus(side));
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1)
            .expand(RADIUS, RADIUS, RADIUS);
        for (Entity entity : world.getEntitiesWithinAABB(Entity.class, area)) {
            if (entity instanceof ITrackPlatform platform) platform.checkRail();
        }
    }

    private void forget(BlockPos pos) {
        Track track = tracks.get(pos);
        if (track != null) track.forget();
    }

    // endregion
    // region What is attached to a track

    /** Every one is listed once, even if it touches several parts. Otherwise it would give its steam twice. */
    public List<TrackPowerUnit> powerUnits(Track track) {
        List<TrackPowerUnit> found = new ArrayList<>();
        for (BlockPos pos : track.powerUnitSpots()) {
            Sighting sighting = sightings.at(pos);
            if (sighting.idleReason == null) continue;
            IPowerUnit unit = WorldView.powerUnitAt(world, pos);
            found.add(new TrackPowerUnit(pos, sighting.idleReason, sighting.blockedVent, unit));
        }
        return found;
    }

    /** Only these can be asked for steam right now. */
    public List<IPowerUnit> loadedPowerUnits(Track track) {
        List<IPowerUnit> found = new ArrayList<>();
        for (TrackPowerUnit powerUnit : powerUnits(track)) if (powerUnit.unit != null) found.add(powerUnit.unit);
        return found;
    }

    public Platforms platforms() {
        return platforms;
    }

    /** Turns off every button that no platform is driving to right now, for example because it was deleted. */
    public void cleanUpButtons(Track track) {
        for (StopPoint button : uncalledButtons(track, platforms.loaded(track))) {
            ButtonLight.turnOff(world, button.rail);
        }
    }

    static List<StopPoint> uncalledButtons(Track track, Collection<ITrackPlatform> platforms) {
        List<StopPoint> uncalled = track.buttons();
        uncalled.removeIf(
            button -> platforms.stream()
                .anyMatch(platform -> platform.isCalledTo(button)));
        return uncalled;
    }

    // endregion
}
