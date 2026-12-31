package com.snellefiets.daycreatures.place;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PopulationTest {

    @Test
    void fiveTreesMakeAWood() {
        assertFalse(Population.isWood(4));
        assertTrue(Population.isWood(5));
    }
}
