package com.snellefiets.daycraftingstation.storage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

/** A storage next to the station: a chest or both halves of a double chest. Only exists on the server. */
class Storage {

    /** A chest, or the two halves of a double chest. Each one is also an IInventory. */
    private final List<TileEntity> chests;
    /** Where they stand, as seen from the station, see {@link CombinedStorage.Part#positions}. */
    private final Offset[] positions;

    Storage(List<TileEntity> chests, Offset[] positions) {
        this.chests = chests;
        this.positions = positions;
    }

    final CombinedStorage.Part part() {
        return new CombinedStorage.Part(isBulk(), stackLimit(), positions, name());
    }

    /** Named on the anvil. Translation only happens on the client, so this is only a custom name. */
    private String name() {
        for (TileEntity chest : chests) {
            if (!((IInventory) chest).hasCustomInventoryName()) continue;
            String name = ((IInventory) chest).getInventoryName();
            if (name != null) return name;
        }
        return "";
    }

    /** This holds the contents. Two Ender Chests of the same color have the same object. */
    final List<Object> backingStores() {
        List<Object> backingStores = new ArrayList<>();
        for (TileEntity chest : chests) backingStores.addAll(BackingStore.of(chest));
        return backingStores;
    }

    /** The slots that may go into the list, including the empty ones. */
    List<RealSlot> realSlots() {
        List<RealSlot> realSlots = new ArrayList<>();
        for (TileEntity chest : chests) {
            for (int slot = 0; slot < ((IInventory) chest).getSizeInventory(); slot++) {
                realSlots.add(new RealSlot(this, chest, slot));
            }
        }
        return realSlots;
    }

    boolean isBulk() {
        return false;
    }

    private int stackLimit() {
        return ((IInventory) chests.get(0)).getInventoryStackLimit();
    }

    final boolean isUsable(EntityPlayer player) {
        for (TileEntity chest : chests) {
            if (chest.isInvalid() || !((IInventory) chest).isUseableByPlayer(player)) return false;
        }
        return true;
    }

    boolean canInsert(IInventory chest, int slot, ItemStack stack) {
        return chest.isItemValidForSlot(slot, stack);
    }

    /** An empty slot says yes too, otherwise the number keys could not put anything in. */
    boolean canExtract(IInventory chest, int slot) {
        return true;
    }
}
