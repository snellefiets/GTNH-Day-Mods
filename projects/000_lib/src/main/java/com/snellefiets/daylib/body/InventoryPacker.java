package com.snellefiets.daylib.body;

import net.minecraft.item.ItemStack;

/**
 * Puts a stack anywhere into the inventory, in the same order as Minecraft: matching stacks first, then free slots. The
 * method of Minecraft itself destroys whatever does not fit in creative mode.
 */
public final class InventoryPacker {

    /** Hotbar and inventory without the off hand of Backhand. */
    private static final int NORMAL_SLOTS = 36;

    /** The little hop of an item that has just arrived, as long as in Minecraft. */
    private static final int ARRIVAL_ANIMATION_TICKS = 5;

    private InventoryPacker() {}

    /** Returns false if something is left in the stack. */
    public static boolean pack(ItemStack stack, ItemStack[] inventory) {
        int slots = Math.min(NORMAL_SLOTS, inventory.length);
        if (stack.isStackable()) {
            for (int slot = 0; slot < slots && stack.stackSize > 0; slot++) fillUp(inventory[slot], stack);
        }
        for (int slot = 0; slot < slots && stack.stackSize > 0; slot++) {
            if (inventory[slot] != null) continue;
            inventory[slot] = stack.splitStack(Math.min(stack.stackSize, stack.getMaxStackSize()));
            inventory[slot].animationsToGo = ARRIVAL_ANIMATION_TICKS;
        }
        return stack.stackSize <= 0;
    }

    private static void fillUp(ItemStack there, ItemStack stack) {
        if (there == null || !there.isItemEqual(stack) || !ItemStack.areItemStackTagsEqual(there, stack)) return;
        int moved = Math.min(stack.stackSize, there.getMaxStackSize() - there.stackSize);
        if (moved <= 0) return;
        there.stackSize += moved;
        there.animationsToGo = ARRIVAL_ANIMATION_TICKS;
        stack.stackSize -= moved;
    }
}
