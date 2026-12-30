package com.snellefiets.daylib.body;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * Backpacks: the backpack in its own slot. The mod is not in the archive of GTNH, that is why this goes through
 * reflection. The player's side asks for the backpack by itself every few seconds.
 */
final class BackpackPlace extends Place {

    private final Constructor<?> openSave;
    private final Method getBackpack;
    private final Method setBackpack;
    private final Class<?> backpackItem;

    BackpackPlace() throws ReflectiveOperationException {
        super(PlaceIds.BACKPACK);
        Class<?> save = Class.forName("de.eydamos.backpack.saves.PlayerSave");
        openSave = save.getConstructor(EntityPlayer.class);
        getBackpack = save.getMethod("getPersonalBackpack");
        setBackpack = save.getMethod("setPersonalBackpack", ItemStack.class);
        backpackItem = Class.forName("de.eydamos.backpack.item.ItemBackpackBase");
    }

    @Override
    public boolean accepts(EntityPlayer player, int slot, ItemStack stack) {
        return backpackItem.isInstance(stack.getItem());
    }

    @Override
    public int stackLimit(EntityPlayer player, int slot) {
        return ONE_ITEM;
    }

    @Override
    public int slotCount(EntityPlayer player) {
        return 1;
    }

    @Override
    public ItemStack get(EntityPlayer player, int slot) {
        try {
            return (ItemStack) getBackpack.invoke(openSave.newInstance(player));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void set(EntityPlayer player, int slot, @Nullable ItemStack stack) {
        try {
            setBackpack.invoke(openSave.newInstance(player), stack);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
