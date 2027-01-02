package com.snellefiets.daytoolstation.client.parts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ListPlaceTest {

    private static final int LEFT = 400;
    private static final int TOP = 200;
    private static final int PARTS = 4;
    private static final int NEI_BAR = 22;

    @Test
    void largeLinesIfThereIsRoom() {
        ListPlace place = ListPlace.find(LEFT, TOP, 278 + NEI_BAR, PARTS);
        assertEquals(18, place.lineHeight);
        assertEquals(278, place.bottom());
    }

    @Test
    void smallLinesInALowWindow() {
        ListPlace place = ListPlace.find(LEFT, TOP, 277 + NEI_BAR, PARTS);
        assertEquals(10, place.lineHeight);
        assertEquals(246, place.bottom());
    }

    @Test
    void nothingIfNotEvenSmallLinesFit() {
        assertNull(ListPlace.find(LEFT, TOP, 245 + NEI_BAR, PARTS));
    }

    @Test
    void fourPartsFitAtFullHdWithNormalScale() {
        int windowTop = (360 - 166) / 2;
        assertEquals(10, ListPlace.find(LEFT, windowTop + 171, 360, PARTS).lineHeight);
    }

    @Test
    void findsTheLineUnderTheMouse() {
        ListPlace place = ListPlace.find(LEFT, TOP, 1000, PARTS);
        assertEquals(0, place.lineAt(LEFT + 3, TOP + 3));
        assertEquals(0, place.lineAt(LEFT + 3, TOP + 20));
        assertEquals(1, place.lineAt(LEFT + 3, TOP + 21));
        assertEquals(3, place.lineAt(LEFT + 122, TOP + 74));
    }

    @Test
    void theBorderIsNoLine() {
        ListPlace place = ListPlace.find(LEFT, TOP, 1000, PARTS);
        assertEquals(ListPlace.NO_LINE, place.lineAt(LEFT + 2, TOP + 10));
        assertEquals(ListPlace.NO_LINE, place.lineAt(LEFT + 123, TOP + 10));
        assertEquals(ListPlace.NO_LINE, place.lineAt(LEFT + 10, TOP + 2));
        assertEquals(ListPlace.NO_LINE, place.lineAt(LEFT + 10, TOP + 75));
    }

    @Test
    void noticesWhatOverlaps() {
        ListPlace place = ListPlace.find(LEFT, TOP, 1000, PARTS);
        assertTrue(place.touches(LEFT - 17, TOP - 17, 18, 18));
        assertTrue(place.touches(LEFT + 125, TOP + 77, 18, 18));
        assertFalse(place.touches(LEFT - 18, TOP, 18, 18));
        assertFalse(place.touches(LEFT + 126, TOP, 18, 18));
        assertFalse(place.touches(LEFT, TOP - 18, 18, 18));
        assertFalse(place.touches(LEFT, TOP + 78, 18, 18));
    }
}
