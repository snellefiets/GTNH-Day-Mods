package com.snellefiets.daytoolstation.repair;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

/** The keys are stored in the config and part of the language keys, the order goes over the network. */
class RepairModeTest {

    @Test
    void keysAndOrderStayAsStored() {
        assertArrayEquals(
            new String[] { "einzeln", "ganze_barren", "voll" },
            Arrays.stream(RepairMode.values())
                .map(RepairMode::key)
                .toArray());
    }

    @Test
    void aSavedChoiceIsFoundAgain() {
        assertEquals(RepairMode.SINGLE, RepairMode.of("einzeln"));
        assertEquals(RepairMode.WHOLE_INGOTS, RepairMode.of("ganze_barren"));
        assertEquals(RepairMode.FULL, RepairMode.of("voll"));
        assertNull(RepairMode.of("whole_ingots"));
    }
}
