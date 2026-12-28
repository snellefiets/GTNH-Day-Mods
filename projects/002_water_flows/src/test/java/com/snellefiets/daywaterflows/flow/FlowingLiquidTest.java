package com.snellefiets.daywaterflows.flow;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FlowingLiquidTest {

    /** Up to 4/8 the head is free, from 5/8 on it is under water. */
    @Test
    void moreThanHalfFullCoversTheHead() {
        for (int steps = 1; steps <= FULL; steps++) {
            assertEquals(steps >= 5, FlowingLiquid.coversHead(FlowingLiquid.metadata(steps)), steps + "/8");
        }
    }

    /** From 8 on the metadata means falling water, that is full. */
    @Test
    void fallingWaterCoversTheHead() {
        for (int metadata = 8; metadata < 16; metadata++) {
            assertTrue(FlowingLiquid.coversHead(metadata), "metadata " + metadata);
        }
    }
}
