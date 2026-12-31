package com.snellefiets.daycreatures.place;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class HomesTest {

    private static final int HOUR = 3600;

    private static void stay(Homes homes, double x, double z, int seconds) {
        for (int i = 0; i < seconds; i++) homes.second(x + i % 20 - 9.5, z);
    }

    @Test
    void countsFromTheMinuteOn() {
        Homes homes = new Homes();
        stay(homes, 100, 50, 30 * 60 - 1);
        assertEquals(
            0,
            homes.homes(30)
                .size());
        stay(homes, 100, 50, 1);
        List<Homes.Place> list = homes.homes(30);
        assertEquals(1, list.size());
        assertEquals(100, list.get(0).x, 2);
        assertEquals(50, list.get(0).z, 2);
    }

    @Test
    void timeAddsUpOverSeveralVisits() {
        Homes homes = new Homes();
        for (int i = 0; i < 6; i++) {
            stay(homes, 0, 0, 5 * 60);
            stay(homes, 500, 0, 4 * 60);
        }
        assertEquals(
            1,
            homes.homes(30)
                .size());
    }

    @Test
    void onlyTheThreeStrongestAreHomes() {
        Homes homes = new Homes();
        for (int i = 1; i <= 5; i++) stay(homes, i * 1000, 0, i * 40 * 60);
        List<Homes.Place> list = homes.homes(30);
        assertEquals(3, list.size());
        assertEquals(5000, list.get(0).x, 3);
        assertEquals(4000, list.get(1).x, 3);
        assertEquals(3000, list.get(2).x, 3);
    }

    @Test
    void aPlaceIsForgottenAfterTenHoursElsewhere() {
        Homes homes = new Homes();
        stay(homes, 0, 0, 20 * HOUR);
        stay(homes, 1000, 0, 10 * HOUR - 1);
        assertEquals(
            2,
            homes.homes(30)
                .size());
        stay(homes, 1000, 0, 1);
        assertEquals(
            1,
            homes.homes(30)
                .size());
        assertEquals(
            1000,
            homes.homes(30)
                .get(0).x,
            3);
    }

    @Test
    void comingBackKeepsAPlace() {
        Homes homes = new Homes();
        stay(homes, 0, 0, HOUR);
        for (int i = 0; i < 10; i++) {
            stay(homes, 1000, 0, 5 * HOUR);
            stay(homes, 0, 0, HOUR / 2);
        }
        assertEquals(
            2,
            homes.homes(30)
                .size());
    }

    @Test
    void travellingDoesNotPushTheBaseOut() {
        Homes homes = new Homes();
        stay(homes, 0, 0, HOUR);
        for (int i = 1; i < 5000; i++) homes.second(i * 10, 0);
        assertTrue(homes.places.size() <= Homes.MOST_PLACES);
        assertEquals(
            0,
            homes.homes(30)
                .get(0).x,
            3);
    }
}
