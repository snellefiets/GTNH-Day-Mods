package com.snellefiets.daylightball;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UnderwaterGlowTest {

    @Test
    void isActiveOnlyDuringTheTick() {
        assertFalse(UnderwaterGlow.isActive());
        UnderwaterGlow.during(() -> assertTrue(UnderwaterGlow.isActive()));
        assertFalse(UnderwaterGlow.isActive());
    }

    @Test
    void isOffAgainAfterAnError() {
        assertThrows(
            IllegalStateException.class,
            () -> UnderwaterGlow.during(() -> { throw new IllegalStateException(); }));
        assertFalse(UnderwaterGlow.isActive());
    }
}
