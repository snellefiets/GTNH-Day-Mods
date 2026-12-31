package com.snellefiets.daycraftingstation.client.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import codechicken.lib.vec.Rectangle4i;

class ListPlaceTest {

    private static final int WIDTH = 80;
    private static final Rectangle4i WINDOW = new Rectangle4i(300, 60, 200, 300);

    private static String find(int screenWidth, int screenHeight, Rectangle4i buttons, int lines) {
        Rectangle4i place = new ListPlace(WINDOW, screenWidth, screenHeight, buttons::intersects).find(WIDTH, lines);
        return place == null ? null : place.x + "," + place.y + " " + place.w + "x" + place.h;
    }

    private static final Rectangle4i NOTHING = new Rectangle4i(0, 0, 1, 1);

    @Test
    void besideTheWindowAtItsTop() {
        assertEquals("502,60 80x71", find(900, 500, NOTHING, 3));
    }

    @Test
    void belowTheButtonsIfAllLinesFitThere() {
        assertEquals("502,130 80x71", find(900, 500, new Rectangle4i(500, 60, 25, 70), 3));
    }

    @Test
    void besideTheButtonsIfMoreLinesFitThere() {
        assertEquals("525,60 80x190", find(900, 300, new Rectangle4i(500, 60, 25, 70), 10));
    }

    /** The size of the window with the smallest screen that Minecraft scales to. */
    @Test
    void nineLinesFitOnASmallScreen() {
        Rectangle4i window = new Rectangle4i(127, 44, 172, 170);
        Rectangle4i place = new ListPlace(window, 427, 240, NOTHING::intersects).find(WIDTH, 9);
        assertEquals(9, ListPlace.linesIn(place.h, 9));
    }

    @Test
    void noRoom() {
        assertNull(find(570, 500, NOTHING, 3));
        assertNull(find(900, 110, NOTHING, 3));
    }

    @Test
    void whatDoesNotFitLeavesRoomForTheRest() {
        assertEquals("502,60 80x118", find(900, 200, NOTHING, 9));
        assertEquals(5, ListPlace.linesIn(118, 9));
        assertEquals(9, ListPlace.linesIn(ListPlace.height(9), 9));
        assertEquals(0, ListPlace.linesIn(10, 9));
    }
}
