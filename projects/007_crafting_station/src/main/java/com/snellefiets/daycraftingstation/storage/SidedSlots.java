package com.snellefiets.daycraftingstation.storage;

import net.minecraft.inventory.ISidedInventory;

/** The slots a block offers on its sides. */
final class SidedSlots {

    static final int SIDES = 6;

    private static final int[] NONE = {};

    private SidedSlots() {}

    /** Some mods answer null instead of an empty list. */
    static int[] of(ISidedInventory inventory, int side) {
        int[] slots = inventory.getAccessibleSlotsFromSide(side);
        return slots == null ? NONE : slots;
    }

    static boolean reachesAll(ISidedInventory inventory, int side) {
        return of(inventory, side).length >= inventory.getSizeInventory();
    }

    static boolean anyReachesAll(ISidedInventory inventory) {
        for (int side = 0; side < SIDES; side++) {
            if (reachesAll(inventory, side)) return true;
        }
        return false;
    }
}
