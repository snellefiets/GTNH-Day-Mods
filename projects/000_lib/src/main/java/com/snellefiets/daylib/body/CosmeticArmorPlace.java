package com.snellefiets.daylib.body;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemStack;

import lain.mods.cos.CosmeticArmorReworked;

/** Cosmetic Armor: the four slots for armor that is only for show. markDirty syncs it with the next tick. */
final class CosmeticArmorPlace extends InventoryPlace {

    private static final int HELMET = 0;

    CosmeticArmorPlace() {
        super(PlaceIds.COSMETIC_ARMOR);
    }

    @Override
    IInventory inventory(EntityPlayer player) {
        return CosmeticArmorReworked.invMan.getCosArmorInventory(player.getUniqueID());
    }

    /**
     * The inventory takes everything. These are the rules of its window: armor of the right kind, and on the head also
     * any block or skull.
     */
    @Override
    public boolean accepts(EntityPlayer player, int slot, ItemStack stack) {
        int kind = ArmorPlace.armorType(player, slot);
        Item item = stack.getItem();
        if (item instanceof ItemArmor armor && armor.armorType == kind) return true;
        return kind == HELMET && (item instanceof ItemBlock || item instanceof ItemSkull);
    }

    @Override
    public int stackLimit(EntityPlayer player, int slot) {
        return ONE_ITEM;
    }
}
