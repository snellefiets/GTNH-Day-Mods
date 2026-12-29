package com.snellefiets.daycraftingstation.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycraftingstation.storage.Offset;

class ViewDirectionTest {

    private static final Offset EAST = new Offset(1, 0, 0);
    private static final Offset SOUTH = new Offset(0, 0, 1);

    /** In Minecraft 0 degrees is south, and it goes on clockwise. */
    @Test
    void degreesBecomeDirections() {
        assertEquals(ViewDirection.SOUTH, ViewDirection.of(0));
        assertEquals(ViewDirection.SOUTH, ViewDirection.of(44));
        assertEquals(ViewDirection.WEST, ViewDirection.of(46));
        assertEquals(ViewDirection.NORTH, ViewDirection.of(180));
        assertEquals(ViewDirection.NORTH, ViewDirection.of(-180));
        assertEquals(ViewDirection.EAST, ViewDirection.of(-90));
        assertEquals(ViewDirection.EAST, ViewDirection.of(270));
        // The angle keeps growing when the player turns in circles
        assertEquals(ViewDirection.WEST, ViewDirection.of(3 * 360 + 90));
    }

    @Test
    void sidesDependOnWhereThePlayerLooks() {
        assertEquals("[right]", side(ViewDirection.NORTH, EAST));
        assertEquals("[left]", side(ViewDirection.SOUTH, EAST));
        assertEquals("[behind]", side(ViewDirection.EAST, EAST));
        assertEquals("[front]", side(ViewDirection.WEST, EAST));
        assertEquals("[front]", side(ViewDirection.NORTH, SOUTH));
        assertEquals("[right]", side(ViewDirection.EAST, SOUTH));
        assertEquals("[left]", side(ViewDirection.WEST, SOUTH));
    }

    private static String side(ViewDirection view, Offset place) {
        return view.sides(place)
            .toString();
    }

    @Test
    void aCornerHasThreeSides() {
        assertEquals("[right, front, below]", side(ViewDirection.NORTH, new Offset(1, -1, 1)));
        assertEquals("[above]", side(ViewDirection.NORTH, new Offset(0, 1, 0)));
    }

    @Test
    void fromLeftToRightThenFromTopToBottomThenFromFrontToBack() {
        Offset left = new Offset(-1, -1, 0);
        Offset above = new Offset(0, 1, 1);
        Offset inFront = new Offset(0, 0, 1);
        Offset behind = new Offset(0, 0, -1);
        Offset right = new Offset(1, 1, 0);
        List<Offset> places = new ArrayList<>(Arrays.asList(right, behind, inFront, above, left));
        places.sort(ViewDirection.NORTH.order());
        assertEquals(Arrays.asList(left, above, inFront, behind, right), places);
    }
}
