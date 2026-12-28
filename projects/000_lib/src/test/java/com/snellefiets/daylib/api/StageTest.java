package com.snellefiets.daylib.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StageTest {

    @Test
    void tiersOfGregTech() {
        assertEquals(Stage.STEAM, Stage.ofTier(0));
        assertEquals(Stage.LV, Stage.ofTier(1));
        assertEquals(Stage.MV, Stage.ofTier(2));
        assertEquals(Stage.LUV, Stage.ofTier(6));
        assertEquals(Stage.UHV, Stage.ofTier(9));
        assertEquals(Stage.UHV, Stage.ofTier(14));
    }

    @Test
    void order() {
        assertTrue(Stage.LV.isAbove(Stage.STEAM));
        assertFalse(Stage.LV.isAbove(Stage.LV));
    }

    @Test
    void unknownNamesFromAnOldWorld() {
        assertEquals(Stage.STONE, Stage.named("NONSENSE"));
    }
}
