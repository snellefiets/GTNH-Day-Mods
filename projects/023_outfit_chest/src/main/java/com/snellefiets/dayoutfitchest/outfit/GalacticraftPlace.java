package com.snellefiets.dayoutfitchest.outfit;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;

import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;

/** Galacticraft: oxygen gear, parachute, frequency module and thermal clothing. */
final class GalacticraftPlace extends InventoryPlace {

    GalacticraftPlace() {
        super("galacticraft");
    }

    @Override
    IInventory inventory(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP mp)) return null;
        GCPlayerStats stats = GCPlayerStats.get(mp);
        return stats == null ? null : stats.extendedInventory;
    }
}
