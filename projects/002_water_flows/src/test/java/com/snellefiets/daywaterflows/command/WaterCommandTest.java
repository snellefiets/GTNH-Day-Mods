package com.snellefiets.daywaterflows.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import net.minecraft.command.NumberInvalidException;

import org.junit.jupiter.api.Test;

class WaterCommandTest {

    @Test
    void stepsAreShownAsBlocks() {
        assertEquals("0", WaterCommand.blocks(0));
        assertEquals("0 7/8", WaterCommand.blocks(7));
        assertEquals("1", WaterCommand.blocks(8));
        assertEquals("1 5/8", WaterCommand.blocks(13));
    }

    @Test
    void sealsAroundThePlayerOrEverywhere() {
        assertEquals(3, WaterCommand.sealingRadius(null, "seal"));
        assertEquals(0, WaterCommand.sealingRadius(null, "seal", "0"));
        assertEquals(8, WaterCommand.sealingRadius(null, "seal", "8"));
        assertEquals(WaterCommand.WHOLE_WORLD, WaterCommand.sealingRadius(null, "seal", "all"));
    }

    @Test
    void anythingElseIsAMistake() {
        assertThrows(NumberInvalidException.class, () -> WaterCommand.sealingRadius(null, "seal", "9"));
        assertThrows(NumberInvalidException.class, () -> WaterCommand.sealingRadius(null, "seal", "everything"));
    }
}
