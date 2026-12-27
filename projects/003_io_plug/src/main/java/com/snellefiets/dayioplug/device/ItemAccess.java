package com.snellefiets.dayioplug.device;

import java.util.BitSet;
import java.util.function.IntPredicate;
import java.util.function.LongSupplier;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Asks an inventory about its slots like a pipe would, but on all six sides: it does not matter on which one the plug
 * sits.
 */
final class ItemAccess {

    private static final int SIDES = ForgeDirection.VALID_DIRECTIONS.length;
    private static final int[] NO_SLOTS = {};

    private final IInventory inventory;
    /** null = no rules per side, all slots are accessible. */
    private final ISidedInventory sideRules;
    private final LongSupplier clock;
    private final CrashGuard guard;

    /** Per side the slots that are accessible, read once per tick. */
    private final BitSet[] accessible = new BitSet[SIDES];
    private long accessibleTick = Long.MIN_VALUE;
    /** Slots that keep asking themselves endlessly when asked about an item. That takes time, so only once. */
    private final BitSet endless = new BitSet();

    /** @param clock counts the ticks of the world */
    ItemAccess(IInventory inventory, LongSupplier clock, CrashGuard guard) {
        this.inventory = inventory;
        sideRules = inventory instanceof ISidedInventory rules ? rules : null;
        this.clock = clock;
        this.guard = guard;
    }

    IInventory inventory() {
        return inventory;
    }

    /** Slots that the device makes accessible on any side. If just looking into one crashes, it is no good. */
    BitSet reachable() {
        BitSet slots = new BitSet();
        if (sideRules == null) {
            slots.set(0, inventory.getSizeInventory());
        } else {
            for (int side = 0; side < SIDES; side++) slots.or(accessible(side));
        }
        for (int slot = slots.nextSetBit(0); slot >= 0; slot = slots.nextSetBit(slot + 1)) {
            if (!canLookInto(slot)) slots.clear(slot);
        }
        return slots;
    }

    private boolean canLookInto(int slot) {
        return guard.ask(false, () -> {
            inventory.getStackInSlot(slot);
            return true;
        });
    }

    private BitSet accessible(int side) {
        long now = clock.getAsLong();
        if (accessibleTick != now) {
            accessibleTick = now;
            for (int i = 0; i < SIDES; i++) accessible[i] = readAccessible(i);
        }
        return accessible[side];
    }

    private BitSet readAccessible(int side) {
        return guard.ask(new BitSet(), () -> {
            BitSet slots = new BitSet();
            int[] given = sideRules.getAccessibleSlotsFromSide(side);
            int slotCount = inventory.getSizeInventory();
            for (int slot : given == null ? NO_SLOTS : given) {
                if (slot >= 0 && slot < slotCount) slots.set(slot);
            }
            return slots;
        });
    }

    ItemStack contents(int slot) {
        if (slot < 0 || slot >= inventory.getSizeInventory()) return null;
        return guard.ask(null, () -> inventory.getStackInSlot(slot));
    }

    /** The thorough check gets here with every item of the pack, so an endless slot must not be asked again. */
    boolean canInsert(int slot, ItemStack stack) {
        if (endless.get(slot)) return false;
        try {
            return inventory.isItemValidForSlot(slot, stack)
                && allowedOnAnySide(slot, side -> sideRules.canInsertItem(slot, stack, side));
        } catch (StackOverflowError error) {
            endless.set(slot);
            guard.report(error);
            return false;
        } catch (RuntimeException | LinkageError error) {
            guard.report(error);
            return false;
        }
    }

    boolean canExtract(int slot, ItemStack stack) {
        return guard.ask(false, () -> allowedOnAnySide(slot, side -> sideRules.canExtractItem(slot, stack, side)));
    }

    private boolean allowedOnAnySide(int slot, IntPredicate isAllowed) {
        if (sideRules == null) return true;
        for (int side = 0; side < SIDES; side++) {
            if (accessible(side).get(slot) && isAllowed.test(side)) return true;
        }
        return false;
    }
}
