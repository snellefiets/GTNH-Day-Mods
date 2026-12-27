package com.snellefiets.dayoutfitchest.outfit;

import java.util.List;

import net.minecraft.item.ItemStack;

/**
 * Moves an outfit between a player and the chest. Every item changes sides right away and on its own, so wherever this
 * is interrupted, nothing is lost and nothing exists twice.
 */
public final class Dressing {

    private final Outfit outfit;
    private final List<GuardedPlace> places;

    public Dressing(Outfit outfit, List<GuardedPlace> places) {
        this.outfit = outfit;
        this.places = places;
    }

    /** Undresses the player. Returns false if the chest was too full for everything. */
    public boolean store() {
        int olderItems = outfit.items()
            .size();
        for (GuardedPlace place : places) {
            if (!store(place, olderItems)) return false;
        }
        return true;
    }

    private boolean store(GuardedPlace place, int olderItems) {
        for (int slot = 0; slot < place.slotCount(); slot++) {
            ItemStack stack = place.removable(slot);
            if (stack == null) continue;
            if (outfit.isFull()) return false;
            if (place.takeOff(slot)) outfit.addBefore(olderItems, new StoredItem(place.id(), slot, stack));
        }
        return true;
    }

    /**
     * Dresses the player: first everything whose slot is free, then the rest into the inventory. Returns false if
     * something had to stay.
     */
    public boolean take(ItemStack[] inventory) {
        outfit.giveOut(this::putOn);
        outfit.giveOut(item -> InventoryPacker.pack(item.stack, inventory));
        return outfit.items()
            .isEmpty();
    }

    private boolean putOn(StoredItem item) {
        for (GuardedPlace place : places) {
            if (place.id()
                .equals(item.place)) {
                return place.putOn(item.slot, item.stack);
            }
        }
        return false;
    }
}
