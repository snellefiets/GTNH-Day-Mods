package com.snellefiets.daywaterflows.displacement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.chunk.Chunk;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowFixtures;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;

class JustDisplacedTest {

    private static final int SPOT = ChunkData.spot(3, 64, 5);
    private static final int BEFORE = 6;

    private final JustDisplaced displaced = new JustDisplaced();
    private FlowingLiquid water;
    private FlowingLiquid creosote;
    private ChunkData data;

    @BeforeEach
    void loadChunk() {
        water = FlowFixtures.liquid(0, "testwater", true);
        creosote = FlowFixtures.liquid(1, "testcreosote", true);
        FlowFixtures.setLiquids(water, creosote);
        data = chunk(-7, 12);
    }

    private static ChunkData chunk(int x, int z) {
        ChunkData data = new ChunkData();
        data.chunk = new Chunk(null, x, z);
        return data;
    }

    private LeftoverSpot at(FlowingLiquid liquid) {
        return new LeftoverSpot(data, liquid, SPOT);
    }

    private void displace(FlowingLiquid liquid, int steps) {
        displaced.add(new Displaced(at(liquid), steps, BEFORE, false));
    }

    /** The game may save before the tick ends. */
    @Test
    void isInTheChunkAtOnce() {
        displace(water, 6);
        assertEquals(6, at(water).steps());
        assertFalse(displaced.isEmpty());
    }

    @Test
    void whoeverPutsBackTheSameAmountHasChangedNothing() {
        displace(water, 6);
        displaced.placed(at(water), BEFORE);
        assertEquals(0, at(water).steps());
        assertTrue(displaced.isEmpty());
    }

    @Test
    void anotherAmountIsNewLiquid() {
        displace(water, 6);
        displaced.placed(at(water), 8);
        assertEquals(6, at(water).steps());
    }

    @Test
    void anotherLiquidPutsNothingBack() {
        displace(water, 6);
        displaced.placed(at(creosote), BEFORE);
        assertEquals(6, at(water).steps());
    }

    @Test
    void nobodyPutsAnythingBackAfterTheTick() {
        displace(water, 6);
        assertEquals(
            1,
            displaced.endTick()
                .size());
        displaced.placed(at(water), BEFORE);
        assertEquals(6, at(water).steps());
    }

    /** Only the last time can be undone, but the steps from both look for room. */
    @Test
    void twiceAtTheSamePlaceKeepsBoth() {
        displace(water, 6);
        displace(water, 2);
        assertEquals(8, at(water).steps());
        displaced.placed(at(water), BEFORE);
        assertEquals(6, at(water).steps());
        assertTrue(displaced.isSearching());
    }

    @Test
    void everyPlaceHasItsTurnAfterTheTick() {
        displace(water, 6);
        displace(creosote, 4);
        assertFalse(displaced.isSearching());
        displaced.endTick();
        assertSame(water, displaced.next().liquid);
        assertSame(creosote, displaced.next().liquid);
        assertFalse(displaced.isSearching());
    }

    @Test
    void whatIsUnloadedStaysInItsChunk() {
        displace(water, 6);
        displaced.endTick();
        displace(creosote, 4);
        displaced.forget(data);
        assertTrue(displaced.isEmpty());
        assertFalse(displaced.isSearching());
        assertEquals(6, at(water).steps());
        assertEquals(4, at(creosote).steps());
    }

    @Test
    void everyPlaceHasItsOwnKey() {
        assertEquals(at(water).key(), at(water).key());
        assertFalse(at(water).key() == at(creosote).key());
        assertFalse(at(water).key() == new LeftoverSpot(data, water, SPOT + 1).key());
        assertFalse(at(water).key() == new LeftoverSpot(chunk(-7, 13), water, SPOT).key());
        assertFalse(at(water).key() == new LeftoverSpot(chunk(12, -7), water, SPOT).key());
    }
}
