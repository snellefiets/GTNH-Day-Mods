package com.snellefiets.dayoutfitchest.outfit;

import java.util.List;

import net.minecraft.item.ItemStack;

import com.snellefiets.daylib.body.GuardedPlace;
import com.snellefiets.daylib.body.InventoryPacker;
import com.snellefiets.daylib.body.StoredItem;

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

    /** Undresses the player. A chest holds one outfit, so nothing happens as long as anything is inside. */
    public void store() {
        if (!outfit.isEmpty()) return;
        for (GuardedPlace place : places) store(place);
    }

    private void store(GuardedPlace place) {
        for (int slot = 0; slot < place.slotCount(); slot++) {
            ItemStack stack = place.removable(slot);
            if (stack != null && place.takeOff(slot)) outfit.add(new StoredItem(place.id(), slot, stack));
        }
    }

    /**
     * Dresses the player: first everything whose slot is free, then the rest into the inventory. Returns false if
     * something had to stay.
     */
    public boolean take(ItemStack[] inventory) {
        outfit.giveOut(this::putOn);
        outfit.giveOut(item -> InventoryPacker.pack(item.stack, inventory));
        return outfit.isEmpty();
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
