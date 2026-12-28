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

import com.snellefiets.daylib.body.StoredItem;

/** The contents of the chest: every item with the slot it belongs to, just like the grave of OpenBlocks keeps them. */
public final class Outfit {

    /** Part of every saved world. */
    private static final String NBT_ITEMS = "Items";

    /** The first one gets its slot back first. In old worlds there may be two for the same slot. */
    private final List<StoredItem> items = new ArrayList<>();

    public List<StoredItem> items() {
        return Collections.unmodifiableList(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    void add(StoredItem item) {
        items.add(item);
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
            StoredItem item = StoredItem.read(list.getCompoundTagAt(i));
            if (item != null) items.add(item);
        }
    }

    public void write(NBTTagCompound nbt) {
        NBTTagList list = new NBTTagList();
        for (StoredItem item : items) list.appendTag(item.write());
        nbt.setTag(NBT_ITEMS, list);
    }
}
