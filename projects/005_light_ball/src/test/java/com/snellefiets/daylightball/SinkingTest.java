package com.snellefiets.daylightball;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SinkingTest {

    @Test
    void floatingBallSinks() {
        assertEquals(Sinking.SINK_SPEED, Sinking.speedInLiquid(Sinking.BUOYANCY));
        assertEquals(Sinking.SINK_SPEED, Sinking.speedInLiquid(0.04));
    }

    /** Otherwise it would float up again from the bottom. */
    @Test
    void ballOnTheBottomKeepsPushingDown() {
        assertEquals(Sinking.SINK_SPEED, Sinking.speedInLiquid(0));
        assertEquals(Sinking.SINK_SPEED, Sinking.speedInLiquid(-0.1));
    }

    @Test
    void fastFallIsNotSlowedDown() {
        assertEquals(-Throw.SPEED, Sinking.speedInLiquid(-Throw.SPEED));
    }

    @Test
    void upwardThrowKeepsItsSpeed() {
        assertEquals(0.06, Sinking.speedInLiquid(0.06));
        assertEquals(Throw.SPEED, Sinking.speedInLiquid(Throw.SPEED));
    }
}
