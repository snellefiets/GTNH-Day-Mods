package com.snellefiets.daycraftingstation.station;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

/**
 * Behaves like a barrel from JABBA, with several compartments like a drawer. Every compartment has one slot to put in
 * and one to take out. When it is almost full, the first one reports a stack that does not exist.
 */
final class TestBarrel extends TileEntity implements ISidedInventory {

    final ItemStack[] type;
    final int[] amount;
    private final int capacity;
    private final ItemStack[] input;
    private final ItemStack[] inputBefore;
    private final ItemStack[] output;
    private final int[] outputBefore;

    TestBarrel(int compartments, int capacity) {
        this.capacity = capacity;
        type = new ItemStack[compartments];
        amount = new int[compartments];
        input = new ItemStack[compartments];
        inputBefore = new ItemStack[compartments];
        output = new ItemStack[compartments];
        outputBefore = new int[compartments];
    }

    TestBarrel fill(int compartment, ItemStack what, int howMuch) {
        type[compartment] = what.copy();
        amount[compartment] = howMuch;
        settle(compartment);
        // Almost full? Then the input reports its invented stack right away
        invent(compartment);
        return this;
    }

    private void settle(int f) {
        if (input[f] != null) {
            if (type[f] == null) type[f] = input[f].copy();
            amount[f] += input[f].stackSize - (inputBefore[f] == null ? 0 : inputBefore[f].stackSize);
            if (amount[f] > capacity) throw new AssertionError("more put in than fits");
        }
        if (output[f] != null) amount[f] -= outputBefore[f] - output[f].stackSize;
        else amount[f] -= outputBefore[f];
        if (amount[f] < 0) throw new AssertionError("more taken out than was there");
        input[f] = null;
        inputBefore[f] = null;
        if (amount[f] == 0) {
            type[f] = null;
            output[f] = null;
            outputBefore[f] = 0;
            return;
        }
        // Always the same stack. If you keep it, the barrel changes it behind your back.
        if (output[f] == null) output[f] = type[f].copy();
        output[f].stackSize = Math.min(maxStack(f), amount[f]);
        outputBefore[f] = output[f].stackSize;
        invent(f);
    }

    private void invent(int f) {
        int free = capacity - amount[f];
        if (type[f] == null || free >= maxStack(f)) return;
        input[f] = type[f].copy();
        input[f].stackSize = maxStack(f) - free;
        inputBefore[f] = input[f].copy();
    }

    private int maxStack(int f) {
        return type[f].getMaxStackSize();
    }

    private boolean isInput(int slot) {
        return slot < type.length;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        int[] all = new int[getSizeInventory()];
        for (int i = 0; i < all.length; i++) all[i] = i;
        return all;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        if (!isInput(slot) || amount[slot] >= capacity) return false;
        return type[slot] == null
            || type[slot].isItemEqual(stack) && ItemStack.areItemStackTagsEqual(type[slot], stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return !isInput(slot) && amount[slot - type.length] > 0;
    }

    @Override
    public int getSizeInventory() {
        return 2 * type.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        settle(slot % type.length);
        return isInput(slot) ? input[slot] : output[slot - type.length];
    }

    @Override
    public ItemStack decrStackSize(int slot, int howMuch) {
        if (isInput(slot)) throw new AssertionError("JABBA crashes here");
        int f = slot - type.length;
        ItemStack taken = output[f].splitStack(Math.min(howMuch, output[f].stackSize));
        settle(f);
        return taken;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (!isInput(slot)) throw new AssertionError("overwrites the stock");
        input[slot] = stack;
        settle(slot);
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public String getInventoryName() {
        return "barrel";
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
    public boolean isUseableByPlayer(EntityPlayer player) {
        return true;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return canInsertItem(slot, stack, 0);
    }

    @Override
    public void markDirty() {}
}
