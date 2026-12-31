package com.snellefiets.daycreatures.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class BirdPosesTest {

    private static final float EXACT = 0.001F;

    @Test
    void afterAnyNumberOfCirclesTheHeadTurnsTheShortWay() {
        for (int circles = -3; circles <= 3; circles++) {
            for (int degrees = -170; degrees <= 170; degrees += 10) {
                assertEquals(Math.toRadians(degrees), BirdPoses.turned(degrees + circles * 360), EXACT);
            }
        }
    }
}
