package com.snellefiets.dayoutfitchest.outfit;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** The four armor slots of Minecraft. */
final class ArmorPlace extends Place {

    ArmorPlace() {
        super("armor");
    }

    @Override
    public int slotCount(EntityPlayer player) {
        return player.inventory.armorInventory.length;
    }

    @Override
    public ItemStack get(EntityPlayer player, int slot) {
        return player.inventory.armorInventory[slot];
    }

    @Override
    public void set(EntityPlayer player, int slot, @Nullable ItemStack stack) {
        player.inventory.armorInventory[slot] = stack;
        player.inventory.markDirty();
    }
}
