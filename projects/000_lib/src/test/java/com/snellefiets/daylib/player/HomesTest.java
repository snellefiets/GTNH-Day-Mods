package com.snellefiets.daylib.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HomesTest {

    private static final int MINUTE = 60;
    private static final int HOUR = 60 * MINUTE;

    private static void stay(Homes homes, double x, double z, int seconds) {
        for (int i = 0; i < seconds; i++) homes.second(x + i % 7, z - i % 5);
    }

    @Test
    void halfAnHour() {
        Homes homes = new Homes();
        stay(homes, 1000, -500, 29 * MINUTE);
        assertFalse(homes.isHomeWithin(200, 1000, -500));
        stay(homes, 1000, -500, MINUTE);
        assertTrue(homes.isHomeWithin(200, 1000, -500));
    }

    @Test
    void distance() {
        Homes homes = new Homes();
        stay(homes, 0, 0, HOUR);
        assertTrue(homes.isHomeWithin(200, 190, 0));
        assertFalse(homes.isHomeWithin(200, 210, 0));
    }

    @Test
    void severalHomesAllCount() {
        Homes homes = new Homes();
        for (int i = 0; i < 5; i++) stay(homes, i * 1000, 0, 40 * MINUTE);
        for (int i = 0; i < 5; i++) assertTrue(homes.isHomeWithin(200, i * 1000, 0), "home " + i);
    }

    @Test
    void walkingAroundIsNoHome() {
        Homes homes = new Homes();
        for (int i = 0; i < HOUR; i++) homes.second(i * 4, 0);
        for (int x = 0; x < HOUR * 4; x += 100) assertFalse(homes.isHomeWithin(200, x, 0));
        assertTrue(homes.places.size() <= Homes.MOST_PLACES);
    }

    @Test
    void forgottenAfterTenHours() {
        Homes homes = new Homes();
        stay(homes, 0, 0, HOUR);
        stay(homes, 5000, 0, 10 * HOUR - 1);
        assertTrue(homes.isHomeWithin(200, 0, 0));
        stay(homes, 5000, 0, 1);
        assertFalse(homes.isHomeWithin(200, 0, 0));
        assertEquals(1, homes.places.size());
    }
}
