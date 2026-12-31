package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HabitatTest {

    private static Habitat area(int trees, float grass, float water) {
        Habitat area = new Habitat(0, 0, trees, 0);
        area.grass = grass;
        area.water = water;
        return area;
    }

    @Test
    void anOtterNeedsWaterAndABank() {
        assertTrue(area(0, 0.5F, 0.2F).suits(Species.OTTER), "grass is enough");
        assertTrue(area(1, 0, 0.2F).suits(Species.OTTER), "and so is a tree");
        assertFalse(area(0, 0, 0.9F).suits(Species.OTTER), "but not the open sea");
        assertFalse(area(9, 0.5F, 0.02F).suits(Species.OTTER), "or a pond");
    }

    /** As in a world from before there were otters. */
    @Test
    void nobodyKnowsWithoutHavingLookedForWater() {
        Habitat area = area(9, 0.5F, Habitat.UNKNOWN);
        assertFalse(area.suits(Species.OTTER));
        assertFalse(area.isBare(Species.OTTER), "no reason to leave");
        assertEquals(0, area.capacity(Food.FISH));
        area.water = 0;
        assertTrue(area.isBare(Species.OTTER));
    }

    @Test
    void aBigLakeIsFullOfFish() {
        assertEquals(0.4F, area(0, 1, 0.1F).capacity(Food.FISH), 1e-6);
        assertEquals(1, area(0, 1, 0.6F).capacity(Food.FISH));
    }
}
