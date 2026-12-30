package com.snellefiets.daylib.body;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** The four armor slots of Minecraft. */
final class ArmorPlace extends Place {

    ArmorPlace() {
        super(PlaceIds.ARMOR);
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

    @Override
    public boolean accepts(EntityPlayer player, int slot, ItemStack stack) {
        return stack.getItem()
            .isValidArmor(stack, armorType(player, slot), player);
    }

    @Override
    public int stackLimit(EntityPlayer player, int slot) {
        return ONE_ITEM;
    }

    /** Minecraft counts the slots from the boots upwards and the kinds of armor from the helmet down. */
    static int armorType(EntityPlayer player, int slot) {
        return player.inventory.armorInventory.length - 1 - slot;
    }
}
