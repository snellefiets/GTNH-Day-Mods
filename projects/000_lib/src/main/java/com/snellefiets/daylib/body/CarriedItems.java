package com.snellefiets.daylib.body;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

/** Copies, empties and fills all slots of a player at once. */
public final class CarriedItems {

    private CarriedItems() {}

    public static List<StoredItem> copy(List<GuardedPlace> places) {
        List<StoredItem> items = new ArrayList<>();
        for (GuardedPlace place : places) {
            for (int slot = 0; slot < place.slotCount(); slot++) {
                ItemStack stack = place.get(slot);
                if (stack != null) items.add(new StoredItem(place.id(), slot, stack.copy()));
            }
        }
        return items;
    }

    /** Contents go first, the last place is what holds them: without its knapsack nobody knows the slots inside. */
    public static void clear(List<GuardedPlace> places) {
        for (int i = places.size() - 1; i >= 0; i--) {
            GuardedPlace place = places.get(i);
            for (int slot = 0; slot < place.slotCount(); slot++) if (place.get(slot) != null) place.takeOff(slot);
        }
    }

    /** Returns false if something is left in the stack. */
    public static boolean putBack(StoredItem item, List<GuardedPlace> places, ItemStack[] inventory) {
        for (GuardedPlace place : places) {
            boolean fits = item.place.equals(place.id());
            if (fits && place.putOn(item.slot, item.stack)) return true;
        }
        return InventoryPacker.pack(item.stack, inventory);
    }
}
