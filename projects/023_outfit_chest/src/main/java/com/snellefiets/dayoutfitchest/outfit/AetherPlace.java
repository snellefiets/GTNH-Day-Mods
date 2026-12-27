package com.snellefiets.dayoutfitchest.outfit;

import java.lang.reflect.Method;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;

/**
 * Aether: gloves, rings, cape, pendant and shield. It does not belong to the pack, that is why this goes through
 * reflection. It syncs every slot on its own.
 */
final class AetherPlace extends InventoryPlace {

    private final Method playerLookup;
    private final Method inventoryLookup;

    AetherPlace() throws ReflectiveOperationException {
        super("aether");
        playerLookup = Class.forName("com.gildedgames.the_aether.player.PlayerAether")
            .getMethod("get", EntityPlayer.class);
        inventoryLookup = Class.forName("com.gildedgames.the_aether.api.player.IPlayerAether")
            .getMethod("getAccessoryInventory");
    }

    @Override
    IInventory inventory(EntityPlayer player) {
        try {
            Object aether = playerLookup.invoke(null, player);
            return aether == null ? null : (IInventory) inventoryLookup.invoke(aether);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
