package com.snellefiets.daylib.body;

import java.util.function.Supplier;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daylib.DayLib;

/**
 * The slots of one group during one use, for example one click. Behind them is the code of other mods and of their
 * items, and all of it may fail, for example after an update. Then this slot is left alone and everything else goes on.
 */
public final class GuardedPlace {

    private enum SlotState {
        EMPTY,
        TAKEN,
        UNKNOWN
    }

    private final Place place;
    private final EntityPlayerMP player;
    private boolean failed;

    public GuardedPlace(Place place, EntityPlayerMP player) {
        this.place = place;
        this.player = player;
    }

    public String id() {
        return place.id;
    }

    public int slotCount() {
        return ask(() -> place.slotCount(player), 0);
    }

    /** null = nothing there, or it stays on. */
    @Nullable
    public ItemStack removable(int slot) {
        return ask(() -> {
            ItemStack stack = place.get(player, slot);
            boolean loose = stack != null && stack.stackSize > 0 && place.canTakeOff(player, stack);
            return loose ? stack : null;
        }, null);
    }

    /** Whatever is there, even if it cannot be taken off. null = nothing. */
    @Nullable
    public ItemStack get(int slot) {
        return ask(() -> {
            ItemStack stack = place.get(player, slot);
            return stack != null && stack.stackSize > 0 ? stack : null;
        }, null);
    }

    /** No for no item, for a slot that does not exist and after a failure. */
    public boolean accepts(int slot, @Nullable ItemStack stack) {
        if (stack == null || !exists(slot)) return false;
        return ask(() -> place.accepts(player, slot, stack), false);
    }

    /** One item if the slot cannot say. */
    public int stackLimit(int slot) {
        return exists(slot) ? ask(() -> place.stackLimit(player, slot), Place.ONE_ITEM) : Place.ONE_ITEM;
    }

    /** Returns true if the player does not have the item anymore. */
    public boolean takeOff(int slot) {
        boolean clean = change(slot, null);
        SlotState now = state(slot);
        return now == SlotState.EMPTY || now == SlotState.UNKNOWN && clean;
    }

    /** Returns true if the player has the item now. A slot that is taken stays as it is. */
    public boolean putOn(int slot, ItemStack stack) {
        if (slot >= slotCount() || state(slot) != SlotState.EMPTY) return false;
        boolean clean = change(slot, stack);
        SlotState now = state(slot);
        return now == SlotState.TAKEN || now == SlotState.UNKNOWN && clean;
    }

    public void sync() {
        ask(() -> {
            place.sync(player);
            return null;
        }, null);
    }

    private boolean exists(int slot) {
        return slot >= 0 && slot < slotCount();
    }

    /** Returns false after a failure. It may have come before or after the change, only the slot itself knows. */
    private boolean change(int slot, @Nullable ItemStack stack) {
        return ask(() -> {
            place.set(player, slot, stack);
            return true;
        }, false);
    }

    private SlotState state(int slot) {
        return ask(() -> place.get(player, slot) == null ? SlotState.EMPTY : SlotState.TAKEN, SlotState.UNKNOWN);
    }

    /** A LinkageError means that the other mod no longer has this class or method. */
    private <T> T ask(Supplier<T> question, T ifItFails) {
        try {
            return question.get();
        } catch (RuntimeException | LinkageError e) {
            // The first one is enough, the others of this use are usually the same
            if (!failed) DayLib.LOG.error("The slots of {} do not work properly", place.id, e);
            failed = true;
            return ifItFails;
        }
    }
}
