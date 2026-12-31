package com.snellefiets.daycraftingstation.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.IntPredicate;

import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

/**
 * A drawer, a drawer controller or a barrel. It only reveals its contents stack by stack: one slot shows the next stack
 * to take out, another one accepts items. When the storage is almost full, the second one reports a stack that does not
 * exist. That is why it never gets into the list.
 */
final class BulkStorage extends Storage {

    private final TileEntity block;
    private final ISidedInventory inventory;
    private final int side;

    BulkStorage(TileEntity block, Offset[] positions, int side) {
        super(Collections.singletonList(block), positions);
        this.block = block;
        this.inventory = (ISidedInventory) block;
        this.side = side;
    }

    @Override
    List<RealSlot> realSlots() {
        List<RealSlot> realSlots = new ArrayList<>();
        for (int slot : SidedSlots.of(inventory, side)) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack != null && inventory.canExtractItem(slot, stack, side)) {
                realSlots.add(new RealSlot(this, block, slot));
            }
        }
        return realSlots;
    }

    @Override
    boolean isBulk() {
        return true;
    }

    String blockName() {
        return block.getClass()
            .getName();
    }

    /** Everything that is in it, not only the next stack. */
    void addPiles(PileList list) {
        if (block.isInvalid()) return;
        if (StorageRule.isDrawers(block)) {
            DrawerPiles.add(block, list);
        } else if (StorageRule.isBarrel(block)) {
            BarrelPiles.add(block, list);
        } else {
            for (RealSlot slot : realSlots()) {
                ItemStack stack = slot.contents();
                if (stack != null) list.add(stack, new Pile(stack, stack.stackSize));
            }
        }
    }

    /** Nothing is put into the slots of the list, {@link #insert} is there for that. */
    @Override
    boolean canInsert(IInventory chest, int slot, ItemStack stack) {
        return false;
    }

    @Override
    boolean canExtract(IInventory chest, int slot) {
        ItemStack stack = inventory.getStackInSlot(slot);
        return stack != null && stack.stackSize > 0 && inventory.canExtractItem(slot, stack, side);
    }

    /**
     * Puts in as much as fits and removes it from the stack. This is how a hopper does it, only with whole stacks and
     * until nothing more fits. The compartments that are
     * already there for this item come first, otherwise it would land in the first empty one of a drawer with four
     * compartments.
     */
    void insert(ItemStack stack, Compartments allowed) {
        insertWhere(slot -> !isEmpty(slot, stack), stack);
        if (allowed == Compartments.ALL) insertWhere(slot -> isEmpty(slot, stack), stack);
    }

    private void insertWhere(IntPredicate wanted, ItemStack stack) {
        int before;
        do {
            before = stack.stackSize;
            for (int slot : SidedSlots.of(inventory, side)) {
                if (stack.stackSize <= 0) return;
                if (inventory.canInsertItem(slot, stack, side) && wanted.test(slot)) insert(slot, stack);
            }
        } while (stack.stackSize < before);
    }

    /** An empty compartment accepts everything, even a completely different item. There is no way to ask directly. */
    private boolean isEmpty(int slot, ItemStack stack) {
        ItemStack foreign = new ItemStack(stack.getItem() == Items.stick ? Items.coal : Items.stick);
        return inventory.canInsertItem(slot, foreign, side);
    }

    private void insert(int slot, ItemStack stack) {
        ItemStack current = inventory.getStackInSlot(slot);
        int limit = Math.min(stack.getMaxStackSize(), inventory.getInventoryStackLimit());
        int amount = Math.min(stack.stackSize, current == null ? limit : limit - current.stackSize);
        if (amount <= 0) return;
        if (current == null) {
            inventory.setInventorySlotContents(slot, stack.splitStack(amount));
        } else {
            stack.stackSize -= amount;
            current.stackSize += amount;
        }
        inventory.markDirty();
        // A barrel only records the new stack when someone looks
        inventory.getStackInSlot(slot);
    }
}
