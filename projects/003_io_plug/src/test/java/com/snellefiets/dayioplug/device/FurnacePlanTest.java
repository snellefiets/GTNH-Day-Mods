package com.snellefiets.dayioplug.device;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;

/** Compares with the blueprints from GregTech: per row from top to bottom, within it from front to back. */
class FurnacePlanTest {

    private static final String[][] BLAST_FURNACE = { { "ccc", "c-c", "ccc" }, { "ccc", "clc", "ccc" },
        { "c~c", "clc", "ccc" }, { "ccc", "ccc", "ccc" } };
    private static final String[][] COKE_OVEN = { { "ccc", "ccc", "ccc" }, { "c~c", "c-c", "ccc" },
        { "ccc", "ccc", "ccc" } };

    /** The test also checks this far around the furnace. */
    private static final int MARGIN = 3;

    @ParameterizedTest
    @EnumSource(value = ForgeDirection.class, names = { "NORTH", "SOUTH", "WEST", "EAST" })
    void blastFurnace(ForgeDirection front) {
        assertEquals(33, compare(FurnacePlan.BLAST_FURNACE, BLAST_FURNACE, 2, front));
    }

    @ParameterizedTest
    @EnumSource(value = ForgeDirection.class, names = { "NORTH", "SOUTH", "WEST", "EAST" })
    void cokeOven(ForgeDirection front) {
        assertEquals(26, compare(FurnacePlan.COKE_OVEN, COKE_OVEN, 1, front));
    }

    @Test
    void slots() {
        assertEquals(6, FurnacePlan.BLAST_FURNACE.inputs + FurnacePlan.BLAST_FURNACE.outputs);
        assertEquals(2, FurnacePlan.COKE_OVEN.inputs + FurnacePlan.COKE_OVEN.outputs);
    }

    /**
     * @param controllerRow the row with the controller, from the top, starting at 0
     * @return this many bricks the furnace has, with the controller
     */
    private static int compare(FurnacePlan plan, String[][] blueprint, int controllerRow, ForgeDirection front) {
        int bricks = 0;
        for (int row = -MARGIN; row < blueprint.length + MARGIN; row++) {
            for (int depth = -MARGIN; depth < 3 + MARGIN; depth++) {
                for (int column = -MARGIN; column < 3 + MARGIN; column++) {
                    boolean brick = isBrick(blueprint, row, depth, column);
                    int[] world = new int[3];
                    ExtendedFacing.of(front)
                        .getWorldOffset(new int[] { column - 1, row - controllerRow, depth }, world);
                    String place = front + " " + row + "/" + depth + "/" + column;
                    assertEquals(brick, plan.contains(front, world[0], world[1], world[2]), place);
                    if (brick) bricks++;
                }
            }
        }
        return bricks;
    }

    private static boolean isBrick(String[][] blueprint, int row, int depth, int column) {
        if (row < 0 || row >= blueprint.length || depth < 0 || depth > 2 || column < 0 || column > 2) return false;
        return "c~".indexOf(blueprint[row][depth].charAt(column)) >= 0;
    }
}
