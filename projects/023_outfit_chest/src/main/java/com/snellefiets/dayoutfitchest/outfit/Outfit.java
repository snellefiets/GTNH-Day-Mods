package com.snellefiets.dayoutfitchest.outfit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

/** The contents of the chest: every item with the slot it belongs to, just like the grave of OpenBlocks keeps them. */
public final class Outfit {

    /** More than all slots of a player together, that was 117 in GTNH 2.9.3. */
    public static final int CAPACITY = 126;

    // These names are part of every saved world
    private static final String NBT_ITEMS = "Items";
    private static final String NBT_PLACE = "Place";
    private static final String NBT_SLOT = "Slot";
    private static final String NBT_STACK = "Stack";

    /** What was stored last comes first, so it is the first to get its slot back. */
    private final List<StoredItem> items = new ArrayList<>();

    public List<StoredItem> items() {
        return Collections.unmodifiableList(items);
    }

    boolean isFull() {
        return items.size() >= CAPACITY;
    }

    /** Behind everything new, but before the older items at the end of the list. */
    void addBefore(int olderItems, StoredItem item) {
        items.add(items.size() - olderItems, item);
    }

    /**
     * Offers every item once and removes it as soon as it was taken. removeIf of ArrayList is no use here: it removes
     * them all together at the end, and after a failure on the way it would not remove any.
     */
    void giveOut(Predicate<StoredItem> taken) {
        for (Iterator<StoredItem> rest = items.iterator(); rest.hasNext();) {
            if (taken.test(rest.next())) rest.remove();
        }
    }

    /** For when the chest is broken. */
    public List<ItemStack> removeAll() {
        List<ItemStack> stacks = new ArrayList<>();
        for (StoredItem item : items) stacks.add(item.stack);
        items.clear();
        return stacks;
    }

    public void read(NBTTagCompound nbt) {
        items.clear();
        NBTTagList list = nbt.getTagList(NBT_ITEMS, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            ItemStack stack = ItemStack.loadItemStackFromNBT(entry.getCompoundTag(NBT_STACK));
            if (stack != null) items.add(new StoredItem(entry.getString(NBT_PLACE), entry.getInteger(NBT_SLOT), stack));
        }
    }

    public void write(NBTTagCompound nbt) {
        NBTTagList list = new NBTTagList();
        for (StoredItem item : items) {
            NBTTagCompound entry = new NBTTagCompound();
            entry.setString(NBT_PLACE, item.place);
            entry.setInteger(NBT_SLOT, item.slot);
            entry.setTag(NBT_STACK, item.stack.writeToNBT(new NBTTagCompound()));
            list.appendTag(entry);
        }
        nbt.setTag(NBT_ITEMS, list);
    }
}
