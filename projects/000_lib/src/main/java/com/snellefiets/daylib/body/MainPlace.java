package com.snellefiets.daylib.body;

import java.lang.reflect.Method;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import cpw.mods.fml.common.Loader;

/** Hotbar and inventory. Backhand appends the off hand as one more slot, so that one is included. */
final class MainPlace extends Place {

    MainPlace() {
        super(PlaceIds.MAIN);
    }

    @Override
    public int slotCount(EntityPlayer player) {
        return player.inventory.mainInventory.length;
    }

    @Override
    public ItemStack get(EntityPlayer player, int slot) {
        return player.inventory.mainInventory[slot];
    }

    @Override
    public void set(EntityPlayer player, int slot, @Nullable ItemStack stack) {
        player.inventory.mainInventory[slot] = stack;
        player.inventory.markDirty();
    }

    @Override
    public boolean accepts(EntityPlayer player, int slot, ItemStack stack) {
        return slot != PlaceIds.OFF_HAND_SLOT || !isKeptOutOfOffHand(stack);
    }

    /** Backhand has a list of such things. It is not part of the build, that is why this goes through reflection. */
    private static boolean isKeptOutOfOffHand(ItemStack stack) {
        if (!Loader.isModLoaded("backhand")) return false;
        try {
            Method question = Class.forName("xonin.backhand.Backhand")
                .getMethod("isOffhandBlacklisted", ItemStack.class);
            return (Boolean) question.invoke(null, stack);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
