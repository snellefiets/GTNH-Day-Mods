package com.snellefiets.daycraftingstation.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import codechicken.lib.vec.Rectangle4i;

class TabPlacesTest {

    /** Width, height and the most chests. On the two smallest there is only room for a single row of tabs. */
    private static final int[][] SCREENS = { { 320, 240, 13 }, { 427, 240, 18 }, { 480, 270, 26 }, { 640, 360, 26 },
        { 960, 540, 26 } };
    private static final int WIDTH = 176;
    private static final int HEIGHT = 166;

    /** The window as Tinkers opens it, in the middle of the screen. */
    private static TabPlaces places(int width, int height, int chests) {
        return new TabPlaces(width, height, window(width, height, HEIGHT), chests);
    }

    private static Rectangle4i window(int screenWidth, int screenHeight, int height) {
        return new Rectangle4i((screenWidth - WIDTH) / 2, (screenHeight - height) / 2, WIDTH, height);
    }

    @Test
    void theFirstTabHangsAtTheLeftEdgeOfTheWindow() {
        Rectangle4i first = places(640, 360, 3).at(0);
        assertEquals((640 - 176) / 2, first.x);
        assertEquals((360 - 166) / 2 + 166, first.y);
    }

    @Test
    void eightTabsPerRowOnALargeScreen() {
        TabPlaces places = places(960, 540, 15);
        assertEquals(places.at(0).y, places.at(7).y);
        assertEquals(places.at(0).x, places.at(8).x);
        assertTrue(places.at(8).y > places.at(7).y);
        assertTrue(places.hangsOnWindow(7));
        assertFalse(places.hangsOnWindow(8));
    }

    @Test
    void everyTabIsOnTheScreenAndNoneCoversAnother() {
        for (int[] screen : SCREENS) {
            for (int chests = 2; chests <= screen[2]; chests++) {
                assertNoOverlap(screen, places(screen[0], screen[1], chests));
            }
        }
    }

    private static void assertNoOverlap(int[] screen, TabPlaces places) {
        for (int i = 0; i < places.count(); i++) {
            Rectangle4i place = places.at(i);
            String where = "tab " + i + " of " + places.count() + " on " + screen[0] + " x " + screen[1];
            assertTrue(place.x >= 0 && place.x + place.w <= screen[0], where);
            assertTrue(place.y >= 0 && place.y + place.h <= screen[1], where);
            for (int other = 0; other < i; other++) assertFalse(place.intersects(places.at(other)), where);
        }
    }

    @Test
    void theMouseFindsTheTabItIsOn() {
        TabPlaces places = places(640, 360, 12);
        for (int i = 0; i < places.count(); i++) {
            assertEquals(i, places.indexAt(places.at(i).x + 10, places.at(i).y + 10));
        }
        assertEquals(TabPlaces.NONE, places.indexAt(places.at(0).x - 5, places.at(0).y));
    }

    @Test
    void neiMayPutNothingOnTheTabs() {
        TabPlaces places = places(640, 360, 2);
        assertTrue(places.cover(new Rectangle4i(places.at(2).x + 5, places.at(2).y + 5, 18, 18)));
        assertFalse(places.cover(new Rectangle4i(0, 0, 18, 18)));
    }

    @Test
    void withoutChestsThereAreNoTabs() {
        TabPlaces places = places(640, 360, 0);
        assertEquals(0, places.count());
        assertEquals(TabPlaces.NONE, places.indexAt(places.at(0).x + 1, places.at(0).y + 1));
    }

    @Test
    void theTabsHangBelowAWindowThatWasMadeHigher() {
        Rectangle4i window = new Rectangle4i(392, 145, WIDTH, 249);
        TabPlaces places = new TabPlaces(960, 540, window, 6);
        assertEquals(394, places.at(0).y);
        assertTrue(places.hangsOnWindow(0));
    }

    @Test
    void noTabCoversTheWindowHoweverHighItIs() {
        for (int[] screen : SCREENS) {
            for (int height = HEIGHT; height <= screen[1] - 8; height++) {
                Rectangle4i window = window(screen[0], screen[1], height);
                for (int chests = 2; chests <= screen[2]; chests++) {
                    TabPlaces places = new TabPlaces(screen[0], screen[1], window, chests);
                    assertNoOverlap(screen, places);
                    assertFalse(places.cover(window), chests + " chests, height " + height + " on " + screen[1]);
                }
            }
        }
    }

    @Test
    void besideTheWindowNoTabHangsOnIt() {
        TabPlaces places = new TabPlaces(480, 270, window(480, 270, 246), 3);
        assertEquals((480 + WIDTH) / 2 + 4, places.at(0).x);
        assertFalse(places.hangsOnWindow(0));
    }
}
