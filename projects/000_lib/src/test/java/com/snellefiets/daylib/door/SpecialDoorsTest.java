package com.snellefiets.daylib.door;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.minecraft.block.Block;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.DoorState;
import com.snellefiets.daylib.liquid.TestBlocks;

class SpecialDoorsTest {

    @Test
    void ordinaryBlockIsNoDoor() {
        Block stone = TestBlocks.create();

        assertNull(SpecialDoors.of(stone));
        assertEquals(DoorState.NONE, DoorState.at(null, 0, 0, 0, stone));
    }

    @Test
    void addedDoorAnswersForItself() {
        Block block = TestBlocks.create();
        SpecialDoors.Door door = (world, x, y, z) -> x == 1;
        SpecialDoors.add(block, door);

        assertSame(door, SpecialDoors.of(block));
        assertEquals(DoorState.CLOSED, DoorState.at(null, 1, 0, 0, block));
        assertEquals(DoorState.OPEN, DoorState.at(null, 0, 0, 0, block));
    }
}
