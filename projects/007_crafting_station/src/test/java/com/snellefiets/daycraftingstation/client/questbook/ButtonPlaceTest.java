package com.snellefiets.daycraftingstation.client.questbook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import codechicken.lib.vec.Rectangle4i;

class ButtonPlaceTest {

    private static final Rectangle4i WINDOW = new Rectangle4i(100, 50, 176, 166);
    private static final Rectangle4i BUTTON_OF_TINKERS = new Rectangle4i(261, 55, 10, 10);

    @Test
    void inAFreeLineItIsAtTheRightEdge() {
        Rectangle4i place = ButtonPlace.find(WINDOW, Collections.emptyList());
        assertEquals(100 + 176 - 5, place.x + place.w);
        assertEquals(54, place.y);
    }

    @Test
    void itGoesLeftOfAButton() {
        Rectangle4i place = ButtonPlace.find(WINDOW, Arrays.asList(BUTTON_OF_TINKERS));
        assertEquals(261 - 2, place.x + place.w);
    }

    @Test
    void itGoesPastSeveralInAnyOrder() {
        List<Rectangle4i> taken = Arrays.asList(new Rectangle4i(240, 52, 18, 18), BUTTON_OF_TINKERS);
        Rectangle4i place = ButtonPlace.find(WINDOW, taken);
        assertEquals(240 - 2, place.x + place.w);
        for (Rectangle4i other : taken) assertFalse(place.intersects(other));
    }

    @Test
    void whatIsBelowTheLineDoesNotMatter() {
        Rectangle4i slot = new Rectangle4i(255, 66, 18, 18);
        assertEquals(
            ButtonPlace.find(WINDOW, Collections.emptyList()).x,
            ButtonPlace.find(WINDOW, Arrays.asList(slot)).x);
    }

    @Test
    void withoutRoomItIsOutsideAtTheTopRightCorner() {
        List<Rectangle4i> slots = new ArrayList<>();
        for (int column = 0; column < 9; column++) slots.add(new Rectangle4i(107 + column * 18, 57, 18, 18));
        Rectangle4i place = ButtonPlace.find(WINDOW, slots);
        assertEquals(100 + 176 + 2, place.x);
        assertEquals(54, place.y);
    }
}
