package com.snellefiets.daylib.api.window;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.body.PlaceIds;

class BodyLayoutTest {

    private static BodyCell cellOf(String place, int slot) {
        List<BodySlotId> slots = new ArrayList<>();
        slots.add(new BodySlotId(place, slot));
        return BodyLayout.arrange(slots)[0];
    }

    private static void assertAt(BodyPart part, int index, BodyCell cell) {
        assertEquals(part, cell.part);
        assertEquals(index, cell.index);
    }

    @Test
    void theOwnThingsHaveTheirPlaces() {
        assertAt(BodyPart.HOTBAR, 8, cellOf(PlaceIds.MAIN, 8));
        assertAt(BodyPart.INVENTORY, 0, cellOf(PlaceIds.MAIN, 9));
        assertAt(BodyPart.OFF_HAND, 0, cellOf(PlaceIds.MAIN, PlaceIds.OFF_HAND_SLOT));
        assertAt(BodyPart.ARMOR, 0, cellOf(PlaceIds.ARMOR, 3));
        assertAt(BodyPart.ARMOR, 3, cellOf(PlaceIds.ARMOR, 0));
        assertAt(BodyPart.GEAR, 2, cellOf(PlaceIds.TINKERS, 3));
        assertAt(BodyPart.GEAR, 4, cellOf(PlaceIds.BACKPACK, 0));
        assertAt(BodyPart.KNAPSACK, 0, cellOf(PlaceIds.TINKERS, PlaceIds.TINKERS_KNAPSACK_SLOT));
        assertAt(BodyPart.KNAPSACK, 27, cellOf(PlaceIds.KNAPSACK, 26));
    }

    @Test
    void everythingElseLinesUpInTheExtrasUntilTheyAreFull() {
        List<BodySlotId> slots = new ArrayList<>();
        slots.add(new BodySlotId(PlaceIds.TINKERS, 4));
        for (int i = 0; i < BodyPart.EXTRAS.size(); i++) slots.add(new BodySlotId(PlaceIds.BAUBLES, i));
        slots.add(new BodySlotId(PlaceIds.MAIN, 0));
        BodyCell[] cells = BodyLayout.arrange(slots);
        assertAt(BodyPart.EXTRAS, 0, cells[0]);
        assertAt(BodyPart.EXTRAS, 1, cells[1]);
        assertNull(cells[BodyPart.EXTRAS.size()]);
        assertAt(BodyPart.HOTBAR, 0, cells[BodyPart.EXTRAS.size() + 1]);
    }

    @Test
    void onlyTheKnapsackAndItsContentsCountAsKnapsack() {
        assertTrue(BodyLayout.isKnapsack(new BodySlotId(PlaceIds.TINKERS, PlaceIds.TINKERS_KNAPSACK_SLOT)));
        assertTrue(BodyLayout.isKnapsack(new BodySlotId(PlaceIds.KNAPSACK, 0)));
        assertFalse(BodyLayout.isKnapsack(new BodySlotId(PlaceIds.TINKERS, 1)));
        assertFalse(BodyLayout.isKnapsack(new BodySlotId(PlaceIds.BAUBLES, 0)));
    }
}
