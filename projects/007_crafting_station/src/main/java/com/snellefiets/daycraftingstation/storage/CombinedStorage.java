package com.snellefiets.daycraftingstation.storage;

import java.util.Collections;
import java.util.List;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * All storages around the station as one single chest. The occupied slots come first, sorted by item, then the free
 * ones. On the server it is {@link ConnectedChests}, on the client {@link StorageMirror}. Both know the layout, so that
 * they calculate every click the same way.
 */
public abstract class CombinedStorage implements IInventory {

    public static final String NAME = "daycraftingstation.storage";
    /** Instead of the number of a storage. */
    public static final int NONE = -1;

    /** What the client has to know about the layout. Minecraft itself sends the items afterwards. */
    public static final class Layout {

        public final Part[] parts;
        /** Per slot the number of its storage and its index in there. */
        public final int[] storageOf;
        public final int[] slotInStorage;
        /** This many slots were occupied when the window was opened. */
        public final int occupied;
        /** The window opens with this: this storage alone or {@link #NONE}, then all. And the main chest. */
        public final int openTab;
        public final int mainChest;

        public Layout(Part[] parts, int[] storageOf, int[] slotInStorage, int occupied, int openTab, int mainChest) {
            this.parts = parts;
            this.storageOf = storageOf;
            this.slotInStorage = slotInStorage;
            this.occupied = occupied;
            this.openTab = openTab;
            this.mainChest = mainChest;
        }
    }

    /** A storage, as far as both sides have to know it. */
    public static final class Part {

        /** Is it a drawer or barrel? */
        public final boolean bulk;
        public final int stackLimit;
        /** Where its blocks stand. The first one touches the station. */
        public final Offset[] positions;
        /** Has a player given it a name? Otherwise empty. */
        public final String name;

        public Part(boolean bulk, int stackLimit, Offset[] positions, String name) {
            this.bulk = bulk;
            this.stackLimit = stackLimit;
            this.positions = positions;
            this.name = name;
        }
    }

    public final Layout layout;

    CombinedStorage(Layout layout) {
        this.layout = layout;
    }

    public final int storageCount() {
        return layout.parts.length;
    }

    public final boolean isBulk(int slot) {
        return isBulkStorage(layout.storageOf[slot]);
    }

    /** Is this storage a drawer or barrel? */
    public final boolean isBulkStorage(int storage) {
        return storage != NONE && layout.parts[storage].bulk;
    }

    public final int stackLimit(int slot) {
        return layout.parts[layout.storageOf[slot]].stackLimit;
    }

    public abstract boolean canExtract(int slot);

    /** The contents of a slot have changed, the chest behind it has to be told. */
    public abstract void changed(int slot);

    /** Puts into a drawer or barrel what fits and removes it from the stack. */
    public abstract void insertIntoBulk(int storage, ItemStack stack, Compartments allowed);

    /** What the client writes on the tabs. The server does not need it. */
    public List<Tab> tabs() {
        return Collections.emptyList();
    }

    /** The storage that the heading speaks of, null for all together. The server does not need it. */
    @Nullable
    public Tab headingTab() {
        return null;
    }

    /**
     * Only this storage is visible now, {@link #NONE} = all together. Only the client needs to know for its heading.
     */
    public void show(int storage) {}

    /** Once per tick, never in the middle of a click: emptied drawers and barrels show their next stack. */
    public void refill() {}

    /** Returns true once if something has happened on the server that the client cannot know. */
    public boolean takeMismatch() {
        return false;
    }

    @Override
    public final int getSizeInventory() {
        return layout.storageOf.length;
    }

    @Override
    public final int getInventoryStackLimit() {
        return 64;
    }

    /** Nothing drops out on closing. */
    @Nullable
    @Override
    public final ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public final boolean hasCustomInventoryName() {
        return false;
    }

    /** It is not known here which slot is meant. That is why the slots of the list call {@link #changed}. */
    @Override
    public final void markDirty() {}

    @Override
    public final void openInventory() {}

    @Override
    public final void closeInventory() {}
}
