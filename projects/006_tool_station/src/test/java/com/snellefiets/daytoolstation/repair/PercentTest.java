package com.snellefiets.daytoolstation.repair;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PercentTest {

    @Test
    void onlyAnIntactToolHasHundred() {
        assertEquals(100, Percent.left(0, 1000));
        assertEquals(99, Percent.left(1, 1000));
    }

    @Test
    void aBrokenToolHasZero() {
        assertEquals(0, Percent.left(688, 688));
        assertEquals(0, Percent.left(700, 688));
    }

    @Test
    void largeDurabilityDoesNotOverflow() {
        assertEquals(50, Percent.left(1_000_000_000, 2_000_000_000));
    }

    @Test
    void withoutDurabilityNothingIsMissing() {
        assertEquals(100, Percent.left(0, 0));
    }
}
