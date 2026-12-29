package com.snellefiets.daycraftingstation.station;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.snellefiets.daycraftingstation.storage.CombinedStorage;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import tconstruct.tools.gui.ChestSlot;

/** A slot from one of the storages. It is only visible if it belongs to the open tab. */
public final class StorageSlot extends ChestSlot {

    /**
     * An invisible slot has this index in the list. Tinkers calculates from it where the slot is in the window, and
     * that is so far down that no click hits it. The plus in NEI turns row and column into a single number, there it
     * must not get in the way of a real slot either.
     */
    private static final int HIDDEN = 50_000_000;

    private final CombinedStorage storage;
    private int listIndex;

    StorageSlot(CombinedStorage storage, int slot) {
        super(storage, slot, slot, 0, 0, 0);
        this.storage = storage;
        this.listIndex = slot < storage.layout.occupied ? slot : HIDDEN;
    }

    boolean isVisible() {
        return listIndex != HIDDEN;
    }

    void show(int newIndex) {
        listIndex = newIndex;
    }

    void hide() {
        listIndex = HIDDEN;
    }

    int storageNumber() {
        return storage.layout.storageOf[getSlotIndex()];
    }

    /** Its index among the slots of its storage. */
    int slotInStorage() {
        return storage.layout.slotInStorage[getSlotIndex()];
    }

    boolean isBulk() {
        return storage.isBulk(getSlotIndex());
    }

    @Override
    public int getVisualIndex() {
        return listIndex;
    }

    /** Should the slot be drawn? */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean func_111238_b() {
        return isVisible() && super.func_111238_b();
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return storage.isItemValidForSlot(getSlotIndex(), stack);
    }

    @Override
    public boolean canTakeStack(EntityPlayer player) {
        return storage.canExtract(getSlotIndex());
    }

    @Override
    public int getSlotStackLimit() {
        return storage.stackLimit(getSlotIndex());
    }

    @Override
    public void onSlotChanged() {
        storage.changed(getSlotIndex());
    }
}
