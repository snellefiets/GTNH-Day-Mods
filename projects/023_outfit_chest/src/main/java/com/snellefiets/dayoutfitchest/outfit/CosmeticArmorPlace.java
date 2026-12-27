package com.snellefiets.dayoutfitchest.outfit;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;

import lain.mods.cos.CosmeticArmorReworked;

/** Cosmetic Armor: the four slots for armor that is only for show. markDirty syncs it with the next tick. */
final class CosmeticArmorPlace extends InventoryPlace {

    CosmeticArmorPlace() {
        super("cosmeticarmor");
    }

    @Override
    IInventory inventory(EntityPlayer player) {
        return CosmeticArmorReworked.invMan.getCosArmorInventory(player.getUniqueID());
    }
}
