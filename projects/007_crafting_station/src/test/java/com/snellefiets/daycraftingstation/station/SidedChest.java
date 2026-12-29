package com.snellefiets.daycraftingstation.station;

import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.stream.IntStream;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

/** A block with sides, like the chests for bees from Forestry or a machine. What it accepts is up to the test. */
public class SidedChest extends TileEntity implements ISidedInventory {

    private final ItemStack[] contents;
    /** What goes into which slot. */
    public Predicate<ItemStack> accepted = stack -> true;
    public IntPredicate mayInsert = slot -> true;
    public IntPredicate mayExtract = slot -> true;
    /** How many of its slots a side reaches, -1 = the mod answers null. */
    public int reachable;

    public SidedChest(int slots) {
        contents = new ItemStack[slots];
        reachable = slots;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return reachable < 0 ? null
            : IntStream.range(0, reachable)
                .toArray();
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return mayExtract.test(slot);
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return mayInsert.test(slot) && accepted.test(stack);
    }

    @Override
    public int getSizeInventory() {
        return contents.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return contents[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        ItemStack current = contents[slot];
        if (current == null) return null;
        if (current.stackSize > amount) return current.splitStack(amount);
        contents[slot] = null;
        return current;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        contents[slot] = stack;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public String getInventoryName() {
        return "chest";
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
}
