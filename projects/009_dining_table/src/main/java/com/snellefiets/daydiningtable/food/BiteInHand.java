package com.snellefiets.daydiningtable.food;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * Swaps the held item for a bite. Some food looks for itself in the hand before it gives its effect, and with an empty
 * hand it may even crash.
 */
final class BiteInHand {

    private final InventoryPlayer inventory;
    private final int slot;
    private final ItemStack bite;
    private final int biteSize;
    /** null = the hand was empty. */
    @Nullable
    final ItemStack heldBefore;

    BiteInHand(InventoryPlayer inventory, ItemStack bite) {
        this.inventory = inventory;
        this.slot = inventory.currentItem;
        this.bite = bite;
        this.biteSize = bite.stackSize;
        this.heldBefore = inventory.getStackInSlot(slot);
        inventory.setInventorySlotContents(slot, bite);
    }

    /**
     * Food that returns the bite untouched may have emptied or refilled the hand itself. Minecraft makes the same
     * difference in EntityPlayer.onItemUseFinish.
     */
    @Nullable
    ItemStack leftover(@Nullable ItemStack returned) {
        boolean isUntouched = returned == bite && bite.stackSize == biteSize;
        return isUntouched ? inventory.getStackInSlot(slot) : returned;
    }

    void putBack() {
        inventory.setInventorySlotContents(slot, heldBefore);
    }
}
