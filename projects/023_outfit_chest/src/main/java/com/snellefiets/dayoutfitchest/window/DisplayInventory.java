package com.snellefiets.dayoutfitchest.window;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.dayoutfitchest.DayOutfitChestBlocks;
import com.snellefiets.dayoutfitchest.outfit.Outfit;

/**
 * What the slots of the window show: copies, never the stored items themselves. So whatever another mod does to these
 * slots, for example sorting them, nothing in the chest changes.
 */
final class DisplayInventory implements IInventory {

    private final ItemStack[] shown = new ItemStack[Outfit.CAPACITY];
    /** Only the player's side may be written to from outside, that is how the message with the contents arrives. */
    private final boolean writable;

    DisplayInventory(boolean writable) {
        this.writable = writable;
    }

    void show(Outfit outfit) {
        for (int slot = 0; slot < shown.length; slot++) {
            shown[slot] = slot < outfit.items()
                .size()
                    ? outfit.items()
                        .get(slot).stack.copy()
                    : null;
        }
    }

    @Override
    public int getSizeInventory() {
        return shown.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return shown[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        return null;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, @Nullable ItemStack stack) {
        if (writable) shown[slot] = stack;
    }

    @Override
    public String getInventoryName() {
        return DayOutfitChestBlocks.NAME;
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {}

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return true;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return false;
    }
}
