package com.snellefiets.daylib.body;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** Slots that the other mod keeps in a normal inventory. */
abstract class InventoryPlace extends Place {

    InventoryPlace(String id) {
        super(id);
    }

    /** null = this player has none. */
    @Nullable
    abstract IInventory inventory(EntityPlayer player);

    @Override
    public int slotCount(EntityPlayer player) {
        IInventory inventory = inventory(player);
        return inventory == null ? 0 : inventory.getSizeInventory();
    }

    @Override
    public ItemStack get(EntityPlayer player, int slot) {
        return inventory(player).getStackInSlot(slot);
    }

    @Override
    public void set(EntityPlayer player, int slot, @Nullable ItemStack stack) {
        IInventory inventory = inventory(player);
        inventory.setInventorySlotContents(slot, stack);
        inventory.markDirty();
    }

    @Override
    public boolean accepts(EntityPlayer player, int slot, ItemStack stack) {
        return inventory(player).isItemValidForSlot(slot, stack);
    }

    @Override
    public int stackLimit(EntityPlayer player, int slot) {
        return inventory(player).getInventoryStackLimit();
    }
}
