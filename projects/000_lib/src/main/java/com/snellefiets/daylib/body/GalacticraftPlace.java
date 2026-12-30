package com.snellefiets.daylib.body;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.inventory.SlotExtendedInventory;

/** Galacticraft: oxygen gear, parachute, frequency module and thermal clothing. */
final class GalacticraftPlace extends InventoryPlace {

    GalacticraftPlace() {
        super(PlaceIds.GALACTICRAFT);
    }

    @Override
    IInventory inventory(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP mp)) return null;
        GCPlayerStats stats = GCPlayerStats.get(mp);
        return stats == null ? null : stats.extendedInventory;
    }

    /** The inventory of Galacticraft says no to everything, its window asks a slot. */
    @Override
    public boolean accepts(EntityPlayer player, int slot, ItemStack stack) {
        return new SlotExtendedInventory(inventory(player), slot, 0, 0).isItemValid(stack);
    }

    @Override
    public int stackLimit(EntityPlayer player, int slot) {
        return ONE_ITEM;
    }
}
