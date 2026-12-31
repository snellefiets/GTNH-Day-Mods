package com.snellefiets.daycraftingstation.storage;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import org.jetbrains.annotations.Nullable;

/**
 * The combined storage on the client. Only this array knows there what is in the chests, the server fills it through
 * the open window.
 */
public final class StorageMirror extends CombinedStorage {

    private final ItemStack[] contents;
    /** In the order in which they are in the window. */
    private final List<Tab> tabs;
    /** The storage that is currently visible on its own. */
    private int openTab;
    /** What is really in the drawers and barrels, null until the server has told. */
    @Nullable
    private List<Pile> bulkContents;

    public StorageMirror(Layout layout, List<Tab> tabs) {
        super(layout);
        this.tabs = tabs;
        openTab = layout.openTab;
        contents = new ItemStack[layout.storageOf.length];
    }

    public void setBulkContents(List<Pile> piles) {
        bulkContents = piles;
    }

    /** Everything in all storages, no matter which tab is open. */
    public void forEachPile(Consumer<Pile> action) {
        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack stack = contents[slot];
            boolean toldByServer = bulkContents != null && isBulk(slot);
            if (stack != null && !toldByServer) action.accept(new Pile(stack, stack.stackSize));
        }
        if (bulkContents != null) bulkContents.forEach(action);
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return contents[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        ItemStack current = contents[slot];
        if (current == null) return null;
        if (current.stackSize > amount) return current.splitStack(amount);
        contents[slot] = null;
        return current;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        contents[slot] = stack;
    }

    @Override
    public void changed(int slot) {}

    /** The server decides whether it really fits. */
    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return !isBulk(slot);
    }

    @Override
    public boolean canExtract(int slot) {
        return true;
    }

    /** Only the server knows how much fits. It sends everything again afterwards, until then: everything fits. */
    @Override
    public void insertIntoBulk(int storage, ItemStack stack, Compartments allowed) {
        int empty = -1;
        for (int slot = 0; slot < contents.length; slot++) {
            if (layout.storageOf[slot] != storage) continue;
            ItemStack current = contents[slot];
            if (current == null) {
                if (empty < 0) empty = slot;
            } else if (ItemKind.isSame(current, stack)) {
                current.stackSize = Math.min(current.getMaxStackSize(), current.stackSize + stack.stackSize);
                stack.stackSize = 0;
                return;
            }
        }
        if (allowed == Compartments.STARTED) return;
        if (empty >= 0) contents[empty] = stack.copy();
        stack.stackSize = 0;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return true;
    }

    @Override
    public List<Tab> tabs() {
        return tabs;
    }

    @Override
    public void show(int storage) {
        openTab = storage;
    }

    @Nullable
    @Override
    public Tab headingTab() {
        for (Tab tab : tabs) if (tab.number == openTab) return tab;
        return null;
    }

    /** The heading above the list. */
    @Override
    public String getInventoryName() {
        Tab tab = headingTab();
        return tab == null ? StatCollector.translateToLocalFormatted(NAME, storageCount()) : tab.title;
    }
}
