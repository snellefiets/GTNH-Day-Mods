package com.snellefiets.daylib.body;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import tconstruct.armor.player.TPlayerStats;

/** What is inside the knapsack of Tinkers' Construct. The player carries it, not the knapsack itself. */
final class KnapsackPlace extends InventoryPlace {

    KnapsackPlace() {
        super(PlaceIds.KNAPSACK);
    }

    @Override
    IInventory inventory(EntityPlayer player) {
        TPlayerStats stats = TPlayerStats.get(player);
        return stats == null ? null : stats.knapsack;
    }

    /** Without a knapsack there is no way to get to these slots. */
    @Override
    public boolean accepts(EntityPlayer player, int slot, ItemStack stack) {
        TPlayerStats stats = TPlayerStats.get(player);
        return stats != null && stats.armor.getStackInSlot(PlaceIds.TINKERS_KNAPSACK_SLOT) != null;
    }
}
