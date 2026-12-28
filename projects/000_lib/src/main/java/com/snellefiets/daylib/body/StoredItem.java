package com.snellefiets.daylib.body;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.jetbrains.annotations.Nullable;

/** An item together with the slot of the player it came from. */
public final class StoredItem {

    // These names are part of every saved world, every filled Outfit Chest has them
    private static final String NBT_PLACE = "Place";
    private static final String NBT_SLOT = "Slot";
    private static final String NBT_STACK = "Stack";

    /** One of {@link PlaceIds}. */
    public final String place;
    public final int slot;
    public final ItemStack stack;

    public StoredItem(String place, int slot, ItemStack stack) {
        this.place = place;
        this.slot = slot;
        this.stack = stack;
    }

    /** null = the item belonged to a mod that is gone. */
    @Nullable
    public static StoredItem read(NBTTagCompound tag) {
        ItemStack stack = ItemStack.loadItemStackFromNBT(tag.getCompoundTag(NBT_STACK));
        return stack == null ? null : new StoredItem(tag.getString(NBT_PLACE), tag.getInteger(NBT_SLOT), stack);
    }

    public NBTTagCompound write() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString(NBT_PLACE, place);
        tag.setInteger(NBT_SLOT, slot);
        tag.setTag(NBT_STACK, stack.writeToNBT(new NBTTagCompound()));
        return tag;
    }
}
