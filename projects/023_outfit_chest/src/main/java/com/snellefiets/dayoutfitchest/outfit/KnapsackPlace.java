package com.snellefiets.dayoutfitchest.outfit;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;

import tconstruct.armor.player.TPlayerStats;

/** What is inside the knapsack of Tinkers' Construct. The player carries it, not the knapsack itself. */
final class KnapsackPlace extends InventoryPlace {

    KnapsackPlace() {
        super("knapsack");
    }

    @Override
    IInventory inventory(EntityPlayer player) {
        TPlayerStats stats = TPlayerStats.get(player);
        return stats == null ? null : stats.knapsack;
    }
}
