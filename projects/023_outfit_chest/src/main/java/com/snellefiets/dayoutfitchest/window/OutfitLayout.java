package com.snellefiets.dayoutfitchest.window;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.snellefiets.daylib.body.PlaceIds;
import com.snellefiets.daylib.body.StoredItem;

/** Decides which slot of the window shows which item of an outfit. */
final class OutfitLayout {

    /** The off hand of Backhand comes right after the normal inventory. */
    private static final int OFF_HAND_SLOT = 36;
    private static final int GOGGLES_SLOT = 0;
    private static final int GLOVES_SLOT = 1;
    private static final int KNAPSACK_SLOT = 2;
    private static final int BELT_SLOT = 3;

    /** Slot of the player to slot of the window. Whatever is not in here belongs to the extras. */
    private static final Map<String, Integer> OWN_CELLS = new HashMap<>();

    static {
        for (int i = 0; i < Section.HOTBAR.size; i++) assign(PlaceIds.MAIN, i, Section.HOTBAR, i);
        for (int i = 0; i < Section.INVENTORY.size; i++) {
            assign(PlaceIds.MAIN, Section.HOTBAR.size + i, Section.INVENTORY, i);
        }
        assign(PlaceIds.MAIN, OFF_HAND_SLOT, Section.OFF_HAND, 0);
        // Minecraft counts the armor from the boots upwards
        for (int i = 0; i < Section.ARMOR.size; i++) {
            assign(PlaceIds.ARMOR, Section.ARMOR.size - 1 - i, Section.ARMOR, i);
        }
        assign(PlaceIds.TINKERS, GOGGLES_SLOT, Section.GEAR, 0);
        assign(PlaceIds.TINKERS, GLOVES_SLOT, Section.GEAR, 1);
        assign(PlaceIds.TINKERS, BELT_SLOT, Section.GEAR, 2);
        assign(PlaceIds.ADVENTURE_BACKPACK, 0, Section.GEAR, 3);
        assign(PlaceIds.BACKPACK, 0, Section.GEAR, 4);
        assign(PlaceIds.TINKERS, KNAPSACK_SLOT, Section.KNAPSACK, 0);
        for (int i = 1; i < Section.KNAPSACK.size; i++) assign(PlaceIds.KNAPSACK, i - 1, Section.KNAPSACK, i);
    }

    private OutfitLayout() {}

    private static void assign(String place, int slot, Section section, int index) {
        OWN_CELLS.put(key(place, slot), section.cell(index));
    }

    private static String key(String place, int slot) {
        return place + " " + slot;
    }

    /**
     * Returns one entry per slot of the window, null = empty. Chests from old worlds may hold two outfits. The second
     * one is among the extras then, and if even those are full, the rest is not shown.
     */
    static StoredItem[] arrange(List<StoredItem> items) {
        StoredItem[] cells = new StoredItem[Section.CELLS];
        int extras = 0;
        for (StoredItem item : items) {
            Integer own = OWN_CELLS.get(key(item.place, item.slot));
            if (own != null && cells[own] == null) {
                cells[own] = item;
            } else if (extras < Section.EXTRAS.size) {
                cells[Section.EXTRAS.cell(extras++)] = item;
            }
        }
        return cells;
    }
}
