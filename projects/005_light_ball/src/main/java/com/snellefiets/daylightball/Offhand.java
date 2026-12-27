package com.snellefiets.daylightball;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import xonin.backhand.api.core.BackhandUtils;

/** The second hand from Backhand. Only use it if the mod is present. */
final class Offhand {

    private Offhand() {}

    static ItemStack of(EntityPlayer player) {
        return BackhandUtils.getOffhandItem(player);
    }
}
