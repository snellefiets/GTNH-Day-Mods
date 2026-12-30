package com.snellefiets.daylib.api.window;

import java.util.List;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * What the side without the player's things shows. It cannot tell what fits, so it allows everything and the server has
 * the last word.
 */
final class MirrorBodyInventory extends BodyInventory {

    private final ItemStack[] shown;

    MirrorBodyInventory(List<BodySlotId> slots) {
        super(slots);
        shown = new ItemStack[slots.size()];
    }

    @Nullable
    @Override
    public ItemStack getStackInSlot(int index) {
        return shown[index];
    }

    @Nullable
    @Override
    public ItemStack decrStackSize(int index, int count) {
        ItemStack there = shown[index];
        if (there == null) return null;
        if (count < there.stackSize) return there.splitStack(count);
        shown[index] = null;
        return there;
    }

    @Override
    public void setInventorySlotContents(int index, @Nullable ItemStack stack) {
        shown[index] = stack;
    }

    @Override
    public boolean canTakeOff(int index) {
        return true;
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return true;
    }

    @Override
    public int stackLimit(int index) {
        return getInventoryStackLimit();
    }

    @Override
    public void markDirty() {}
}
