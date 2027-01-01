package com.snellefiets.dayblocklabels.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import com.snellefiets.dayblocklabels.label.BlockFace;
import com.snellefiets.dayblocklabels.label.Label;

class FaceMemoryTest {

    private static final int SOUTH = 3;
    private static final double[] FULL = { 0, 0, 0, 1, 1, 1 };

    private final FaceMemory memory = new FaceMemory();
    private final Label label = new Label(SOUTH, 7, 0);
    private int measured;

    private BlockFace faceAt(Label asked, long now) {
        return memory.get(asked, now, () -> {
            measured++;
            return new BlockFace(FULL, SOUTH, 0);
        });
    }

    @Test
    void faceIsMeasuredOncePerSecond() {
        BlockFace first = faceAt(label, 100);
        assertSame(first, faceAt(label, 100));
        assertSame(first, faceAt(label, 119));
        assertEquals(1, measured);
        faceAt(label, 120);
        assertEquals(2, measured);
    }

    @Test
    void everyLabelHasItsOwnFace() {
        faceAt(label, 100);
        faceAt(new Label(SOUTH, 7, 0), 100);
        assertEquals(2, measured);
    }

    @Test
    void faceIsMeasuredAgainWhenTimeRunsBackwards() {
        faceAt(label, 100);
        faceAt(label, 50);
        assertEquals(2, measured);
    }
}
