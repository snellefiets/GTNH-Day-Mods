package com.snellefiets.daylib.body;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

/** Slots without a player. It can fail at every single step, just like another mod. */
public final class FakePlace extends Place {

    public enum Step {
        COUNT,
        GET,
        CAN_TAKE_OFF,
        BEFORE_SET,
        AFTER_SET,
        ACCEPTS,
        SYNC
    }

    public final ItemStack[] slots;
    Step failing;
    /** From this slot on. COUNT and SYNC do not know a slot, they always fail. */
    int failingFrom;
    Throwable failure = new IllegalStateException("broken on purpose");
    public boolean cursed;
    public int synced;

    public FakePlace(String id, ItemStack... slots) {
        super(id);
        this.slots = slots;
    }

    public void failAt(Step step, int fromSlot, Throwable how) {
        failing = step;
        failingFrom = fromSlot;
        failure = how;
    }

    private void step(Step step, int slot) {
        if (failing != step || slot < failingFrom) return;
        if (failure instanceof Error error) throw error;
        throw (RuntimeException) failure;
    }

    @Override
    public int slotCount(EntityPlayer player) {
        step(Step.COUNT, Integer.MAX_VALUE);
        return slots.length;
    }

    @Override
    public ItemStack get(EntityPlayer player, int slot) {
        step(Step.GET, slot);
        return slots[slot];
    }

    @Override
    public boolean canTakeOff(EntityPlayer player, ItemStack stack) {
        step(Step.CAN_TAKE_OFF, Integer.MAX_VALUE);
        return !cursed;
    }

    @Override
    public void set(EntityPlayer player, int slot, ItemStack stack) {
        step(Step.BEFORE_SET, slot);
        slots[slot] = stack;
        step(Step.AFTER_SET, slot);
    }

    @Override
    public boolean accepts(EntityPlayer player, int slot, ItemStack stack) {
        step(Step.ACCEPTS, slot);
        return true;
    }

    @Override
    public void sync(EntityPlayerMP player) {
        step(Step.SYNC, Integer.MAX_VALUE);
        synced++;
    }
}
