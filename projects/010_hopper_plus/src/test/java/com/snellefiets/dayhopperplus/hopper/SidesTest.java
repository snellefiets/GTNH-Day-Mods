package com.snellefiets.dayhopperplus.hopper;

import static net.minecraftforge.common.util.ForgeDirection.DOWN;
import static net.minecraftforge.common.util.ForgeDirection.EAST;
import static net.minecraftforge.common.util.ForgeDirection.NORTH;
import static net.minecraftforge.common.util.ForgeDirection.UNKNOWN;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static net.minecraftforge.common.util.ForgeDirection.WEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

class SidesTest {

    @Test
    void withoutSavedInputItIsOppositeTheOutput() {
        for (ForgeDirection output : ForgeDirection.VALID_DIRECTIONS) {
            assertSides(output.getOpposite(), output, Sides.of(output.ordinal(), null));
        }
    }

    @Test
    void savedInputCounts() {
        assertSides(NORTH, UP, Sides.of(UP.ordinal(), NORTH));
    }

    @Test
    void unusableSavedInputIsIgnored() {
        assertSides(DOWN, UP, Sides.of(UP.ordinal(), UP));
        assertSides(DOWN, UP, Sides.of(UP.ordinal(), UNKNOWN));
    }

    @Test
    void unknownMetadataMeansOutputAtTheBottom() {
        assertSides(UP, DOWN, Sides.of(15, null));
    }

    @Test
    void outputMovesAndTheInputStays() {
        assertSides(
            WEST,
            NORTH,
            Sides.of(EAST.ordinal(), WEST)
                .withOutput(NORTH));
    }

    @Test
    void outputOnTheInputSwapsTheTwo() {
        assertSides(
            EAST,
            WEST,
            Sides.of(EAST.ordinal(), WEST)
                .withOutput(WEST));
    }

    @Test
    void turningNeverPutsBothOnOneSide() {
        for (ForgeDirection output : ForgeDirection.VALID_DIRECTIONS) {
            for (ForgeDirection input : ForgeDirection.VALID_DIRECTIONS) {
                for (ForgeDirection target : ForgeDirection.VALID_DIRECTIONS) {
                    Sides turned = Sides.of(output.ordinal(), input)
                        .withOutput(target);
                    assertEquals(target, turned.output);
                    assertNotEquals(target, turned.input);
                }
            }
        }
    }

    private static void assertSides(ForgeDirection input, ForgeDirection output, Sides actual) {
        assertEquals(input + " to " + output, actual.input + " to " + actual.output);
    }
}
