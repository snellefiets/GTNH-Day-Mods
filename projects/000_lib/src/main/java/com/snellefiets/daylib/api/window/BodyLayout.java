package com.snellefiets.daylib.api.window;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.snellefiets.daylib.body.PlaceIds;

/** Decides which slot of the window shows which slot of the player. */
final class BodyLayout {

    private static final int GOGGLES_SLOT = 0;
    private static final int GLOVES_SLOT = 1;
    private static final int BELT_SLOT = 3;

    /** The slots with a place of their own. Whatever is not in here belongs to the extras. */
    private static final Map<BodySlotId, BodyCell> OWN_CELLS = new HashMap<>();

    static {
        for (int i = 0; i < BodyPart.HOTBAR.size(); i++) assign(PlaceIds.MAIN, i, BodyPart.HOTBAR, i);
        for (int i = 0; i < BodyPart.INVENTORY.size(); i++) {
            assign(PlaceIds.MAIN, BodyPart.HOTBAR.size() + i, BodyPart.INVENTORY, i);
        }
        assign(PlaceIds.MAIN, PlaceIds.OFF_HAND_SLOT, BodyPart.OFF_HAND, 0);
        // Minecraft counts the armor from the boots upwards
        for (int i = 0; i < BodyPart.ARMOR.size(); i++) {
            assign(PlaceIds.ARMOR, BodyPart.ARMOR.size() - 1 - i, BodyPart.ARMOR, i);
        }
        assign(PlaceIds.TINKERS, GOGGLES_SLOT, BodyPart.GEAR, 0);
        assign(PlaceIds.TINKERS, GLOVES_SLOT, BodyPart.GEAR, 1);
        assign(PlaceIds.TINKERS, BELT_SLOT, BodyPart.GEAR, 2);
        assign(PlaceIds.ADVENTURE_BACKPACK, 0, BodyPart.GEAR, 3);
        assign(PlaceIds.BACKPACK, 0, BodyPart.GEAR, 4);
        assign(PlaceIds.TINKERS, PlaceIds.TINKERS_KNAPSACK_SLOT, BodyPart.KNAPSACK, 0);
        for (int i = 1; i < BodyPart.KNAPSACK.size(); i++) assign(PlaceIds.KNAPSACK, i - 1, BodyPart.KNAPSACK, i);
    }

    private BodyLayout() {}

    private static void assign(String place, int slot, BodyPart part, int index) {
        OWN_CELLS.put(new BodySlotId(place, slot), new BodyCell(part, index));
    }

    /** Whether it is the knapsack or a slot inside it. */
    static boolean isKnapsack(BodySlotId id) {
        BodyCell own = OWN_CELLS.get(id);
        return own != null && own.part == BodyPart.KNAPSACK;
    }

    /** Returns one entry per slot of the player, in the same order. null = the window has no room for it. */
    static BodyCell[] arrange(List<BodySlotId> slots) {
        BodyCell[] cells = new BodyCell[slots.size()];
        int extras = 0;
        for (int i = 0; i < cells.length; i++) {
            cells[i] = OWN_CELLS.get(slots.get(i));
            if (cells[i] == null && extras < BodyPart.EXTRAS.size()) {
                cells[i] = new BodyCell(BodyPart.EXTRAS, extras++);
            }
        }
        return cells;
    }
}
