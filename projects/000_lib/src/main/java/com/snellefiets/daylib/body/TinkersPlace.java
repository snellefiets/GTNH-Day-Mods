package com.snellefiets.daylib.body;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import tconstruct.TConstruct;
import tconstruct.armor.inventory.SlotAccessory;
import tconstruct.armor.player.TPlayerStats;
import tconstruct.util.network.ArmourGuiSyncPacket;

/** Tinkers' Construct: gloves, belt, knapsack and heart canisters. */
final class TinkersPlace extends InventoryPlace {

    private static final int FIRST_CANISTER_SLOT = 4;
    private static final int CANISTERS_PER_SLOT = 10;

    TinkersPlace() {
        super(PlaceIds.TINKERS);
    }

    @Override
    IInventory inventory(EntityPlayer player) {
        TPlayerStats stats = TPlayerStats.get(player);
        return stats == null ? null : stats.armor;
    }

    /** The inventory of Tinkers says no to everything, its window asks a slot. */
    @Override
    public boolean accepts(EntityPlayer player, int slot, ItemStack stack) {
        return new SlotAccessory(inventory(player), slot, 0, 0, ONE_ITEM).isItemValid(stack);
    }

    @Override
    public int stackLimit(EntityPlayer player, int slot) {
        return slot < FIRST_CANISTER_SLOT ? ONE_ITEM : CANISTERS_PER_SLOT;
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
