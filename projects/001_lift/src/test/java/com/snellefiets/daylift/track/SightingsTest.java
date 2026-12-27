package com.snellefiets.daylift.track;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.world.ChunkCoordIntPair;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.IdleReason;

/** What the lift knows about spots whose chunk is not loaded. */
class SightingsTest {

    private static final ChunkCoordIntPair CHUNK = new ChunkCoordIntPair(0, 0);
    private static final BlockPos SPOT = new BlockPos(3, 70, 5);
    private static final Sighting UNIT = Sighting.ofPowerUnit(IdleReason.NONE, null);

    private final Set<ChunkCoordIntPair> loaded = new HashSet<>();
    private final Map<BlockPos, Sighting> world = new HashMap<>();
    private final Sightings sightings = new Sightings(new Sightings.Source() {

        @Override
        public boolean isLoaded(ChunkCoordIntPair chunk) {
            return loaded.contains(chunk);
        }

        @Override
        public Sighting look(BlockPos pos) {
            return world.getOrDefault(pos, Sighting.NOTHING);
        }
    });

    @BeforeEach
    void unitInALoadedChunk() {
        loaded.add(CHUNK);
        world.put(SPOT, UNIT);
    }

    @Test
    void staysKnownWhileTheChunkIsAway() {
        assertSame(UNIT, sightings.at(SPOT));
        loaded.clear();
        world.clear();
        assertSame(UNIT, sightings.at(SPOT));
        // Back again, now the world counts
        loaded.add(CHUNK);
        assertSame(Sighting.NOTHING, sightings.at(SPOT));
    }

    /** Built or broken since the last time somebody asked. */
    @Test
    void looksOnceMoreBeforeTheChunkIsGone() {
        BlockPos vent = new BlockPos(3, 71, 5);
        sightings.at(SPOT);
        world.put(SPOT, Sighting.ofPowerUnit(IdleReason.VENT_BLOCKED, vent));
        sightings.lookAgain(CHUNK);
        loaded.clear();
        assertEquals(IdleReason.VENT_BLOCKED, sightings.at(SPOT).idleReason);
        assertEquals(vent, sightings.at(SPOT).blockedVent);
    }

    @Test
    void loadsOnlyWhatWasNeverSeen() {
        loaded.clear();
        assertSame(Sighting.NOTHING, sightings.at(SPOT));
        assertSame(UNIT, sightings.at(SPOT, loaded::add));
        loaded.clear();
        assertSame(UNIT, sightings.at(SPOT, chunk -> { throw new AssertionError("seen before"); }));
    }

    /** There is no terrain yet. As soon as there is, it counts. */
    @Test
    void aMissingChunkIsAskedForAgain() {
        loaded.clear();
        assertSame(Sighting.NOTHING, sightings.at(SPOT, chunk -> false));
        assertSame(UNIT, sightings.at(SPOT, loaded::add));
    }

    @Test
    void nothingAboveAndBelowTheWorld() {
        assertNull(sightings.at(new BlockPos(3, -1, 5), chunk -> { throw new AssertionError("below"); }).part);
        assertNull(sightings.at(new BlockPos(3, 256, 5), chunk -> { throw new AssertionError("above"); }).part);
    }
}
