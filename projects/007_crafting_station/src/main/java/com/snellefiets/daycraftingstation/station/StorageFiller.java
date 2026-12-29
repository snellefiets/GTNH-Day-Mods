package com.snellefiets.daycraftingstation.station;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.storage.CombinedStorage;
import com.snellefiets.daycraftingstation.storage.Compartments;
import com.snellefiets.daycraftingstation.storage.ItemKind;

/**
 * Decides into which slots of the storages a stack goes. Every method takes away from the stack what has found a place.
 */
final class StorageFiller {

    /** null = there is nothing around the station. */
    @Nullable
    private final CombinedStorage storage;
    private final StorageSlots slots;
    /** Per storage the kinds that were in it when the window was opened. */
    private final List<Set<ItemKind>> initialKinds = new ArrayList<>();
    private boolean refused;

    StorageFiller(@Nullable CombinedStorage storage, StorageSlots slots) {
        this.storage = storage;
        this.slots = slots;
    }

    /** Only the first time, once the contents are known. */
    void rememberInitialKinds() {
        if (!initialKinds.isEmpty()) return;
        for (int number = 0; number < slots.storageCount(); number++) {
            Set<ItemKind> kinds = new HashSet<>();
            for (StorageSlot slot : slots.of(number)) if (slot.getHasStack()) kinds.add(ItemKind.of(slot.getStack()));
            initialKinds.add(kinds);
        }
    }

    /** Things go where they belong, and the rest goes into the main chest. Without one it stays in the stack. */
    void bringHome(ItemStack stack, int mainChest) {
        fillUp(stack);
        ItemKind kind = ItemKind.of(stack);
        for (int number = 0; number < slots.storageCount(); number++) {
            if (knows(number, kind)) fillFreeSlots(number, stack);
        }
        if (mainChest != CombinedStorage.NONE) insert(mainChest, stack);
    }

    void insert(int number, ItemStack stack) {
        fillUp(number, stack);
        fillFreeSlots(number, stack);
    }

    /** By a click with something in the hand on this slot of a drawer or barrel. */
    void insertByHand(StorageSlot slot, ItemStack held, int amount) {
        ItemStack current = slot.getStack();
        if (current != null && !ItemKind.isSame(current, held)) return;
        ItemStack inserted = held.splitStack(amount);
        Compartments allowed = current == null ? Compartments.ALL : Compartments.STARTED;
        storage.insertIntoBulk(slot.storageNumber(), inserted, allowed);
        held.stackSize += inserted.stackSize;
    }

    /** Only onto stacks that are already there. */
    void fillUp(ItemStack stack) {
        for (int number = 0; number < slots.storageCount(); number++) fillUp(number, stack);
    }

    /** Returns true once if a chest did not want something. The client does not know that. */
    boolean takeRefused() {
        boolean was = refused;
        refused = false;
        return was;
    }

    private void fillUp(int number, ItemStack stack) {
        if (stack.stackSize <= 0) return;
        if (storage.isBulkStorage(number)) {
            storage.insertIntoBulk(number, stack, Compartments.STARTED);
            return;
        }
        for (StorageSlot slot : slots.of(number)) {
            if (stack.stackSize <= 0) return;
            ItemStack current = slot.getStack();
            if (current == null || !ItemKind.canStack(current, stack)) continue;
            int amount = Math.min(stack.stackSize, limit(slot, stack) - current.stackSize);
            if (amount <= 0) continue;
            stack.stackSize -= amount;
            current.stackSize += amount;
            slot.onSlotChanged();
        }
    }

    private void fillFreeSlots(int number, ItemStack stack) {
        if (stack.stackSize <= 0) return;
        if (storage.isBulkStorage(number)) {
            storage.insertIntoBulk(number, stack, Compartments.ALL);
            return;
        }
        for (StorageSlot slot : slots.of(number)) {
            if (stack.stackSize <= 0) return;
            if (slot.getHasStack()) continue;
            if (slot.isItemValid(stack)) {
                slot.putStack(stack.splitStack(Math.min(stack.stackSize, limit(slot, stack))));
            } else {
                refused = true;
            }
        }
    }

    private static int limit(StorageSlot slot, ItemStack stack) {
        return Math.min(slot.getSlotStackLimit(), stack.getMaxStackSize());
    }

    /** Is or was this kind in this storage? */
    private boolean knows(int number, ItemKind kind) {
        if (!initialKinds.isEmpty() && initialKinds.get(number)
            .contains(kind)) {
            return true;
        }
        for (StorageSlot slot : slots.of(number)) {
            if (slot.getHasStack() && kind.equals(ItemKind.of(slot.getStack()))) return true;
        }
        return false;
    }
}
