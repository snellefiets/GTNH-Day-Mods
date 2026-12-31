package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

class RotaTest {

    private static final List<double[]> MIDDLE = Collections.singletonList(new double[] { 64, 64 });

    @Test
    void nearbyEveryRoundCountsAndTheClosestPartComesFirst() {
        Rota rota = new Rota();
        rota.note(new Sector(1, 0), 6);
        rota.note(new Sector(0, 0), 6);
        rota.note(new Sector(0, -1), 7);
        assertEquals(Arrays.asList(new Sector(0, 0), new Sector(1, 0)), rota.due(7, MIDDLE));
    }

    @Test
    void farAwaySomeRoundsPileUp() {
        Rota rota = new Rota();
        Sector late = new Sector(50, 0);
        Sector later = new Sector(0, 50);
        rota.note(late, 4);
        rota.note(later, 9);
        rota.note(later, 3);
        assertTrue(
            rota.due(6, MIDDLE)
                .isEmpty());
        assertEquals(Collections.singletonList(later), rota.due(7, MIDDLE));
        assertEquals(Arrays.asList(later, late), rota.due(8, MIDDLE), "the one that waited longer comes first");
    }

    @Test
    void aBedCountsLikeAPlayer() {
        Rota rota = new Rota();
        rota.note(new Sector(50, 0), 6);
        assertEquals(
            1,
            rota.due(7, Arrays.asList(MIDDLE.get(0), new double[] { 6400, 0 }))
                .size());
        assertTrue(
            rota.due(7, MIDDLE)
                .isEmpty());
    }

    @Test
    void sectorsFindEverythingClose() {
        SectorMap<String> map = new SectorMap<>();
        map.add(-1, -1, "a");
        map.add(127, 0, "b");
        map.add(400, 0, "c");
        List<String> found = new ArrayList<>();
        map.around(100, 0, 110, found::add);
        assertEquals(Arrays.asList("a", "b"), found);
        map.remove(127, 0, "b");
        found.clear();
        map.around(new Sector(0, 0), 3, found::add);
        assertEquals(Arrays.asList("a", "c"), found);
    }
}
