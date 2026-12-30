package com.snellefiets.daylib.api.window;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daylib.body.GuardedPlace;

/** The slots of a player on the server. Every change goes to the mod that owns the slot. */
final class PlayerBodyInventory extends BodyInventory {

    private final Map<String, GuardedPlace> places = new LinkedHashMap<>();
    private final Consumer<ItemStack> drop;

    PlayerBodyInventory(List<GuardedPlace> places, Consumer<ItemStack> drop) {
        super(slotsOf(places));
        for (GuardedPlace place : places) this.places.put(place.id(), place);
        this.drop = drop;
    }

    private static List<BodySlotId> slotsOf(List<GuardedPlace> places) {
        List<BodySlotId> slots = new ArrayList<>();
        for (GuardedPlace place : places) {
            int count = place.slotCount();
            for (int slot = 0; slot < count; slot++) slots.add(new BodySlotId(place.id(), slot));
        }
        return slots;
    }

    private GuardedPlace place(int index) {
        return places.get(slots().get(index).place);
    }

    private int slot(int index) {
        return slots().get(index).slot;
    }

    @Nullable
    @Override
    public ItemStack getStackInSlot(int index) {
        return place(index).get(slot(index));
    }

    @Nullable
    @Override
    public ItemStack decrStackSize(int index, int count) {
        ItemStack there = getStackInSlot(index);
        if (there == null || !canTakeOff(index) || !place(index).takeOff(slot(index))) return null;
        if (count >= there.stackSize) return there;
        ItemStack taken = there.splitStack(count);
        putOnOrDrop(index, there);
        return taken;
    }

    @Override
    public void setInventorySlotContents(int index, @Nullable ItemStack stack) {
        place(index).takeOff(slot(index));
        if (stack != null && stack.stackSize > 0) putOnOrDrop(index, stack);
    }

    private void putOnOrDrop(int index, ItemStack stack) {
        if (!place(index).putOn(slot(index), stack)) drop.accept(stack);
    }

    @Override
    public boolean canTakeOff(int index) {
        return getStackInSlot(index) == null || place(index).removable(slot(index)) != null;
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return place(index).accepts(slot(index), stack);
    }

    @Override
    public int stackLimit(int index) {
        return place(index).stackLimit(slot(index));
    }

    @Override
    public void markDirty() {
        for (GuardedPlace place : places.values()) place.sync();
    }
}
