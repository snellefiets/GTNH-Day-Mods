package com.snellefiets.dayoutfitchest.outfit;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** Hotbar and inventory. Backhand appends the off hand as one more slot, so that one is included. */
final class MainPlace extends Place {

    MainPlace() {
        super("main");
    }

    @Override
    public int slotCount(EntityPlayer player) {
        return player.inventory.mainInventory.length;
    }

    @Override
    public ItemStack get(EntityPlayer player, int slot) {
        return player.inventory.mainInventory[slot];
    }

    @Override
    public void set(EntityPlayer player, int slot, @Nullable ItemStack stack) {
        player.inventory.mainInventory[slot] = stack;
        player.inventory.markDirty();
    }
}
