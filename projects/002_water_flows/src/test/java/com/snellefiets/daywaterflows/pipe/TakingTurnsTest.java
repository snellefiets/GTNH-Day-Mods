package com.snellefiets.daywaterflows.pipe;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TakingTurnsTest {

    private static final int SIDES = 6;

    private final TakingTurns turns = new TakingTurns(SIDES);
    private final int[] received = new int[SIDES];

    /** Everyone takes up to this much. */
    private int handOut(int liters, int each) {
        return turns.handOut(liters, (side, offered) -> {
            int taken = Math.min(offered, each);
            received[side] += taken;
            return taken;
        });
    }

    /** There is only enough for one at a time. After six times everyone has had it once. */
    @Test
    void everyoneComesFirstOnce() {
        for (int i = 0; i < SIDES; i++) {
            assertEquals(125, handOut(125, 1000));
        }
        assertArrayEquals(new int[] { 125, 125, 125, 125, 125, 125 }, received);
    }

    @Test
    void goesOnWithWhatIsLeft() {
        assertEquals(125, handOut(125, 50));
        assertArrayEquals(new int[] { 50, 50, 25, 0, 0, 0 }, received);
    }

    @Test
    void nobodyTakesAnything() {
        assertEquals(0, handOut(125, 0));
    }
}
