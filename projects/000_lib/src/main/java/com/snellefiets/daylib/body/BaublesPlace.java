package com.snellefiets.daylib.body;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import baubles.api.BaublesApi;
import baubles.api.IBauble;

/** Baubles Expanded: amulet, rings, belt, head, gauntlet and all the others. It syncs every slot on its own. */
final class BaublesPlace extends InventoryPlace {

    BaublesPlace() {
        super(PlaceIds.BAUBLES);
    }

    @Override
    IInventory inventory(EntityPlayer player) {
        return BaublesApi.getBaubles(player);
    }

    @Override
    public boolean canTakeOff(EntityPlayer player, ItemStack stack) {
        return !(stack.getItem() instanceof IBauble bauble) || bauble.canUnequip(stack, player);
    }
}
