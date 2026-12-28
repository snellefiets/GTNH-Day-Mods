package com.snellefiets.daywaterflows.displacement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowFixtures;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;

class WaitingLeftoversTest {

    private final Set<FlowingLiquid> running = new HashSet<>();
    private final List<Integer> visited = new ArrayList<>();
    private int budget = Integer.MAX_VALUE;
    private final WaitingLeftovers waiting = new WaitingLeftovers(running::contains, () -> visited.size() >= budget);
    private FlowingLiquid water;
    private FlowingLiquid creosote;
    private ChunkData data;

    @BeforeEach
    void fillChunk() {
        water = FlowFixtures.liquid(0, "testwater", true);
        creosote = FlowFixtures.liquid(1, "testcreosote", true);
        FlowFixtures.setLiquids(water, creosote);
        running.addAll(Arrays.asList(water, creosote));
        data = new ChunkData();
        data.leftovers.change(water, 1, 8);
        data.leftovers.change(water, 2, 8);
        data.leftovers.change(creosote, 3, 8);
        waiting.add(data);
    }

    private void tick(int times) {
        for (int i = 0; i < times; i++) {
            waiting.tick(place -> visited.add(place.spot));
        }
    }

    @Test
    void everyPlaceHasOneTurnPerRound() {
        tick(WaitingLeftovers.EVERY_TICKS - 1);
        assertEquals(Collections.emptyList(), visited);
        tick(1);
        assertEquals(Arrays.asList(1, 2, 3), visited);
        tick(WaitingLeftovers.EVERY_TICKS);
        assertEquals(Arrays.asList(1, 2, 3, 1, 2, 3), visited);
    }

    @Test
    void goesOnWhereTheTimeWasUp() {
        budget = 1;
        tick(WaitingLeftovers.EVERY_TICKS);
        assertEquals(Collections.singletonList(1), visited);
        budget = 3;
        tick(1);
        assertEquals(Arrays.asList(1, 2, 3), visited);
    }

    @Test
    void whatStandsStillWaits() {
        running.remove(water);
        tick(WaitingLeftovers.EVERY_TICKS);
        assertEquals(Collections.singletonList(3), visited);
        running.add(water);
        waiting.switchOver();
        tick(WaitingLeftovers.EVERY_TICKS);
        assertEquals(Arrays.asList(3, 1, 2, 3), visited);
    }

    @Test
    void anUnloadedChunkIsForgotten() {
        budget = 1;
        tick(WaitingLeftovers.EVERY_TICKS);
        waiting.forget(data);
        budget = Integer.MAX_VALUE;
        tick(2 * WaitingLeftovers.EVERY_TICKS);
        assertEquals(Collections.singletonList(1), visited);
    }

    @Test
    void anEmptyChunkHasNoTurnAnymore() {
        for (int i = 0; i < 2 * WaitingLeftovers.EVERY_TICKS; i++) {
            waiting.tick(place -> {
                visited.add(place.spot);
                place.change(-place.steps());
            });
        }
        data.leftovers.change(water, 9, 8);
        tick(WaitingLeftovers.EVERY_TICKS);
        assertEquals(Arrays.asList(1, 2, 3), visited);
    }
}
