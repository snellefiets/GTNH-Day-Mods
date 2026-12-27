package com.snellefiets.dayoutfitchest.outfit;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.NBTTagCompound;

import tconstruct.TConstruct;
import tconstruct.armor.player.TPlayerStats;
import tconstruct.util.network.ArmourGuiSyncPacket;

/** Tinkers' Construct: gloves, belt, knapsack and heart canisters. */
final class TinkersPlace extends InventoryPlace {

    TinkersPlace() {
        super("tconstruct");
    }

    @Override
    IInventory inventory(EntityPlayer player) {
        TPlayerStats stats = TPlayerStats.get(player);
        return stats == null ? null : stats.armor;
    }

    /** The same message Tinkers sends when a player joins the world. It covers the knapsack as well. */
    @Override
    public void sync(EntityPlayerMP player) {
        TPlayerStats stats = TPlayerStats.get(player);
        if (stats == null) return;
        // Heart canisters in the slots of Baubles count here too
        stats.armor.recalculateHealth(player, stats);
        NBTTagCompound tag = new NBTTagCompound();
        stats.saveNBTData(tag);
        TConstruct.packetPipeline.sendTo(new ArmourGuiSyncPacket(tag), player);
    }
}
