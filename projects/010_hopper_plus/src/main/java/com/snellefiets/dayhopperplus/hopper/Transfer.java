package com.snellefiets.dayhopperplus.hopper;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Moves one item from one storage to another, by the rules of the normal hopper. If a foreign storage crashes on the
 * way, the item is put where it belongs and the crash is passed on.
 */
final class Transfer {

    private static final int BOTTOM = ForgeDirection.DOWN.ordinal();
    /** For Minecraft this means: from no side in particular, every slot counts. */
    private static final int NO_SIDE = -1;

    private Transfer() {}

    /**
     * @param slots how many slots of the own storage are emptied, can be more than it currently offers
     * @param side  the side of the target that is touched
     */
    static boolean push(IInventory own, int slots, IInventory target, int side) {
        if (target instanceof ISidedInventory inventory ? isFull(inventory, side) : isFull(target)) return false;
        for (int slot = 0; slot < slots; slot++) {
            if (own.getStackInSlot(slot) != null && pushSlot(own, slot, target, side)) return true;
        }
        return false;
    }

    private static boolean pushSlot(IInventory own, int slot, IInventory target, int side) {
        ItemStack before = own.getStackInSlot(slot)
            .copy();
        ItemStack moving = own.decrStackSize(slot, 1);
        try {
            if (insert(target, moving, side)) {
                target.markDirty();
                return true;
            }
        } catch (RuntimeException | LinkageError | StackOverflowError crash) {
            own.setInventorySlotContents(slot, before);
            if (hasReceived(target, moving)) own.decrStackSize(slot, 1);
            throw crash;
        }
        own.setInventorySlotContents(slot, before);
        return false;
    }

    /** Minecraft either puts the stack itself into an empty slot or uses it up to fill another one. */
    private static boolean hasReceived(IInventory target, ItemStack moving) {
        if (moving.stackSize == 0) return true;
        for (int slot = 0; slot < target.getSizeInventory(); slot++) {
            if (target.getStackInSlot(slot) == moving) return true;
        }
        return false;
    }

    /** @param side the side of the source that is touched */
    static boolean pull(IInventory own, IInventory source, int side) {
        if (source instanceof ISidedInventory inventory) return pullFromSide(own, inventory, side);
        for (int slot = 0; slot < source.getSizeInventory(); slot++) {
            if (pullSlot(own, source, slot)) return true;
        }
        return false;
    }

    /**
     * Takes what would come out at the bottom, no matter which side is touched. Only if there is no slot at all at the
     * bottom, the touched side counts. Empty slots count as well: at a furnace without a finished item it waits.
     */
    private static boolean pullFromSide(IInventory own, ISidedInventory source, int touchedSide) {
        int side = BOTTOM;
        int[] slots = source.getAccessibleSlotsFromSide(side);
        if (slots == null || slots.length == 0) {
            side = touchedSide;
            slots = source.getAccessibleSlotsFromSide(side);
        }
        if (slots == null) return false;
        for (int slot : slots) {
            ItemStack stack = source.getStackInSlot(slot);
            if (stack != null && source.canExtractItem(slot, stack, side) && pullSlot(own, source, slot)) return true;
        }
        return false;
    }

    /** Only takes something out if there is room here. In some storages, what you put back disappears. */
    private static boolean pullSlot(IInventory own, IInventory source, int slot) {
        ItemStack stack = source.getStackInSlot(slot);
        if (stack == null || stack.stackSize <= 0 || !fits(own, stack)) return false;
        ItemStack before = stack.copy();
        ItemStack moving;
        try {
            moving = source.decrStackSize(slot, 1);
        } catch (RuntimeException | LinkageError | StackOverflowError crash) {
            if (hasGivenOne(source, slot, before)) insert(own, before.splitStack(1), NO_SIDE);
            throw crash;
        }
        if (insert(own, moving, NO_SIDE)) {
            source.markDirty();
            return true;
        }
        source.setInventorySlotContents(slot, before);
        return false;
    }

    private static boolean hasGivenOne(IInventory source, int slot, ItemStack before) {
        ItemStack left = source.getStackInSlot(slot);
        return left == null ? before.stackSize == 1 : left.stackSize == before.stackSize - 1;
    }

    /** @return whether all of it found room */
    private static boolean insert(IInventory target, ItemStack stack, int side) {
        ItemStack rest = TileEntityHopper.func_145889_a(target, stack, side);
        return rest == null || rest.stackSize == 0;
    }

    static boolean isFull(IInventory inventory) {
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            if (hasRoom(inventory.getStackInSlot(slot))) return false;
        }
        return true;
    }

    /**
     * The normal hopper checks the same way before it puts something in. When things are backed up, this is much
     * cheaper than trying every time.
     */
    private static boolean isFull(ISidedInventory inventory, int side) {
        int[] slots = inventory.getAccessibleSlotsFromSide(side);
        // Some storages answer like this instead of with an empty list. Minecraft would crash when putting something in
        if (slots == null) return true;
        for (int slot : slots) {
            if (hasRoom(inventory.getStackInSlot(slot))) return false;
        }
        return true;
    }

    private static boolean fits(IInventory own, ItemStack incoming) {
        for (int slot = 0; slot < own.getSizeInventory(); slot++) {
            ItemStack there = own.getStackInSlot(slot);
            if (hasRoom(there) && (there == null || isSameItem(there, incoming))) return true;
        }
        return false;
    }

    private static boolean hasRoom(ItemStack there) {
        return there == null || there.stackSize < there.getMaxStackSize();
    }

    private static boolean isSameItem(ItemStack there, ItemStack incoming) {
        return there.isItemEqual(incoming) && ItemStack.areItemStackTagsEqual(there, incoming);
    }
}
