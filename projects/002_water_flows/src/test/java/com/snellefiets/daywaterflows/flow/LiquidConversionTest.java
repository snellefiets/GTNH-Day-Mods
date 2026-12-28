package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Lava at 0, 5, 0 has turned to stone. Exactly one block of water pays for it. */
class LiquidConversionTest {

    private static final String ABOVE = "0 6 0";
    private static final String NORTH = "0 5 -1";
    private static final String SOUTH = "0 5 1";
    private static final String WEST = "-1 5 0";
    private static final String EAST = "1 5 0";

    private final List<String> asked = new ArrayList<>();

    /** @param wet where there is water */
    private void evaporate(String... wet) {
        asked.clear();
        LiquidConversion.evaporateOne(0, 5, 0, (x, y, z) -> {
            String place = x + " " + y + " " + z;
            asked.add(place);
            return Arrays.asList(wet)
                .contains(place);
        });
    }

    @Test
    void theOneAboveGoesFirst() {
        evaporate(ABOVE, NORTH, EAST);
        assertEquals(Arrays.asList(ABOVE), asked);
    }

    @Test
    void thenTheFirstSideInMinecraftsOrder() {
        evaporate(WEST, EAST);
        assertEquals(Arrays.asList(ABOVE, NORTH, SOUTH, WEST), asked);
    }

    /** Water below lava never makes it hiss. */
    @Test
    void neverLooksBelow() {
        evaporate();
        assertEquals(Arrays.asList(ABOVE, NORTH, SOUTH, WEST, EAST), asked);
    }
}
