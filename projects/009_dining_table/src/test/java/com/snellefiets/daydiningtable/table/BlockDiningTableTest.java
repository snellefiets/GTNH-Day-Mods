package com.snellefiets.daydiningtable.table;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.daydiningtable.GameStandIn;

class BlockDiningTableTest {

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
    }

    @Test
    void theMetadataIsTheFront() {
        assertEquals(ForgeDirection.NORTH, BlockDiningTable.frontSide(2));
        assertEquals(ForgeDirection.SOUTH, BlockDiningTable.frontSide(3));
        assertEquals(ForgeDirection.WEST, BlockDiningTable.frontSide(4));
        assertEquals(ForgeDirection.EAST, BlockDiningTable.frontSide(5));
    }

    @Test
    void withoutAFrontItIsTheSouth() {
        for (int meta : new int[] { 0, 1, 6, 7, 15 }) {
            assertEquals(ForgeDirection.SOUTH, BlockDiningTable.frontSide(meta));
        }
    }
}
