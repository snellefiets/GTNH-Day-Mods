package com.snellefiets.daylightball;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EndlessAgeTest {

    /** Minecraft removes a dropped item at this age. */
    private static final int EXPIRES_AT = 6000;
    private static final int TICKS_PER_HOUR = 72000;

    @Test
    void neverGetsOldEnoughToExpire() {
        int age = 0;
        for (int tick = 0; tick < TICKS_PER_HOUR; tick++) {
            age = EndlessAge.startOverInTime(age) + 1;
            assertTrue(age < EXPIRES_AT);
        }
    }

    /** A ball with a constant age once stayed in the lava, because ArchaicFix never moved it. */
    @Test
    void ageKeepsMoving() {
        int age = 0;
        for (int tick = 0; tick < TICKS_PER_HOUR; tick++) {
            int next = EndlessAge.startOverInTime(age) + 1;
            assertTrue(next != age);
            age = next;
        }
    }

    @Test
    void everyFourthTickStaysEveryFourthTick() {
        for (int age = 0; age < EXPIRES_AT; age++) {
            assertEquals(age % 4, EndlessAge.startOverInTime(age) % 4);
        }
    }
}
