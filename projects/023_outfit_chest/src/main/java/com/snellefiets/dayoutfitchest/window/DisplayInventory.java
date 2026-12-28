package com.snellefiets.dayoutfitchest.window;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daylib.body.StoredItem;
import com.snellefiets.dayoutfitchest.DayOutfitChestBlocks;
import com.snellefiets.dayoutfitchest.outfit.Outfit;

/**
 * What the slots of the window show: copies, never the stored items themselves. So whatever another mod does to these
 * slots, for example sorting them, nothing in the chest changes.
 */
final class DisplayInventory implements IInventory {

    private final ItemStack[] shown = new ItemStack[Section.CELLS];
    /** Only the player's side may be written to from outside, that is how the message with the contents arrives. */
    private final boolean writable;

    DisplayInventory(boolean writable) {
        this.writable = writable;
    }

    void show(Outfit outfit) {
        StoredItem[] cells = OutfitLayout.arrange(outfit.items());
        for (int cell = 0; cell < shown.length; cell++) {
            shown[cell] = cells[cell] == null ? null : cells[cell].stack.copy();
        }
    }

    boolean isUsed(Section section) {
        for (int index = 0; index < section.size; index++) {
            if (shown[section.cell(index)] != null) return true;
        }
        return false;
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
