package com.snellefiets.daycraftingstation.storage;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import org.jetbrains.annotations.Nullable;

/** A real slot in a real chest. If the block is gone, it is empty and accepts nothing. */
final class RealSlot {

    private final Storage storage;
    private final TileEntity block;
    private final IInventory chest;
    private final int slot;

    RealSlot(Storage storage, TileEntity block, int slot) {
        this.storage = storage;
        this.block = block;
        this.chest = (IInventory) block;
        this.slot = slot;
    }

    /** The stack itself, not a copy. */
    @Nullable
    ItemStack contents() {
        return block.isInvalid() ? null : chest.getStackInSlot(slot);
    }

    @Nullable
    ItemStack take(int amount) {
        return block.isInvalid() ? null : chest.decrStackSize(slot, amount);
    }

    void set(@Nullable ItemStack stack) {
        if (!block.isInvalid()) chest.setInventorySlotContents(slot, stack);
    }

    /** Only a chest that is told also saves. */
    void changed() {
        if (!block.isInvalid()) chest.markDirty();
    }

    boolean canInsert(ItemStack stack) {
        return !block.isInvalid() && storage.canInsert(chest, slot, stack);
    }

    boolean canExtract() {
        return !block.isInvalid() && storage.canExtract(chest, slot);
    }
}
