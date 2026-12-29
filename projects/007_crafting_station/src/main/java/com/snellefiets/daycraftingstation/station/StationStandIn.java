package com.snellefiets.daycraftingstation.station;

import java.lang.ref.WeakReference;
import java.util.stream.IntStream;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.storage.CombinedStorage;

import tconstruct.tools.logic.CraftingStationLogic;

/**
 * Stands in for the real station while its window is open. The crafting grid stays in the real one, every question
 * about it is passed on there. Only the chest next to it is new: instead of one chest it is the
 * {@link CombinedStorage}. Never stands in the world and is never saved.
 */
public final class StationStandIn extends CraftingStationLogic {

    private static final int COLUMNS = 6;

    private final CraftingStationLogic real;
    /** Tinkers holds its chest only weakly, so someone else has to hold it. */
    @Nullable
    private final CombinedStorage storage;
    private final WeakReference<?>[] chests;

    public StationStandIn(CraftingStationLogic real, @Nullable CombinedStorage storage, boolean toolStation,
        boolean clickIntoGrid) {
        this.real = real;
        this.storage = storage;
        setWorldObj(real.getWorldObj());
        xCoord = real.xCoord;
        yCoord = real.yCoord;
        zCoord = real.zCoord;
        tinkerTable = toolStation;
        shiftClickToGrid = clickIntoGrid;
        chest = storage == null ? null : new WeakReference<>(storage);
        // The window knows the free slots, but only shows them once something is in them
        slotCount = storage == null ? 0 : storage.layout.occupied;
        chestSize = slotCount;
        invColumns = COLUMNS;
        invRows = (slotCount + COLUMNS - 1) / COLUMNS;
        chests = new WeakReference<?>[] { chest };
    }

    @Nullable
    CombinedStorage storage() {
        return storage;
    }

    // The chest next to it --------------------------------------------------------------------

    @Override
    public Container getGuiContainer(InventoryPlayer playerInventory, World world, int x, int y, int z) {
        return new StationContainer(playerInventory, this, x, y, z);
    }

    @Override
    public int[] getFirstInventorySlots() {
        return storage == null ? new int[0]
            : IntStream.range(0, storage.getSizeInventory())
                .toArray();
    }

    @Override
    public WeakReference[] getInventories() {
        return chests;
    }

    @Override
    public IInventory getFirstInventory() {
        return storage;
    }

    // The crafting grid -----------------------------------------------------------------------

    @Override
    public ItemStack getStackInSlot(int slot) {
        return real.getStackInSlot(slot);
    }

    @Override
    public boolean isStackInSlot(int slot) {
        return real.isStackInSlot(slot);
    }

    @Override
    public int getSizeInventory() {
        return real.getSizeInventory();
    }

    @Override
    public int getInventoryStackLimit() {
        return real.getInventoryStackLimit();
    }

    @Override
    public boolean canDropInventorySlot(int slot) {
        return real.canDropInventorySlot(slot);
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        real.setInventorySlotContents(slot, stack);
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        return real.decrStackSize(slot, amount);
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return real.getStackInSlotOnClosing(slot);
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return real.isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return real.isUseableByPlayer(player);
    }

    @Override
    public void markDirty() {
        real.markDirty();
    }

    /** Remembers per slot whether its contents came from a chest. Shift + click then brings them back there. */
    @Override
    public boolean prefersSideInventory(int slot) {
        return real.prefersSideInventory(slot);
    }

    @Override
    public void setSideInventoryPreference(int slot, boolean fromChest) {
        real.setSideInventoryPreference(slot, fromChest);
    }

    @Override
    public int getSideInventoryPreferences() {
        return real.getSideInventoryPreferences();
    }

    @Override
    public void setSideInventoryPreferences(int fromChest) {
        real.setSideInventoryPreferences(fromChest);
    }

    // The name ----------------------------------------------------------------------------------

    @Override
    public String getInvName() {
        return real.getInvName();
    }

    @Override
    public void setInvName(String name) {
        real.setInvName(name);
    }

    @Override
    public String getInventoryName() {
        return real.getInventoryName();
    }

    @Override
    public boolean hasCustomInventoryName() {
        return real.hasCustomInventoryName();
    }

    @Override
    public boolean isInvNameLocalized() {
        return real.isInvNameLocalized();
    }
}
