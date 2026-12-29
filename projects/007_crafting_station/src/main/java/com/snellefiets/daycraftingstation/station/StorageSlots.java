package com.snellefiets.daycraftingstation.station;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.inventory.Slot;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.storage.CombinedStorage;
import com.snellefiets.daycraftingstation.storage.ItemKind;

/** The slots of all storages, and at which place of the list each one is visible. */
final class StorageSlots {

    private final List<StorageSlot> all = new ArrayList<>();
    /** Per storage filled from the front, as in the chest itself. */
    private final List<List<StorageSlot>> byStorage = new ArrayList<>();
    private int visible;

    StorageSlots(List<Slot> window, int storageCount, int visible) {
        this.visible = visible;
        for (int i = 0; i < storageCount; i++) byStorage.add(new ArrayList<>());
        for (Slot slot : window) {
            if (!(slot instanceof StorageSlot storageSlot)) continue;
            all.add(storageSlot);
            byStorage.get(storageSlot.storageNumber())
                .add(storageSlot);
        }
        for (List<StorageSlot> slots : byStorage) slots.sort(Comparator.comparingInt(StorageSlot::slotInStorage));
    }

    int storageCount() {
        return byStorage.size();
    }

    List<StorageSlot> all() {
        return all;
    }

    /** By its number in the window, where they come last. null = it belongs to no storage. */
    @Nullable
    StorageSlot at(int slotNumber) {
        int index = slotNumber - StationContainer.FIRST_STORAGE_SLOT;
        return index >= 0 && index < all.size() ? all.get(index) : null;
    }

    /** null = it does not belong to a drawer or barrel. */
    @Nullable
    StorageSlot bulkAt(int slotNumber) {
        StorageSlot slot = at(slotNumber);
        return slot != null && slot.isBulk() ? slot : null;
    }

    List<StorageSlot> of(int storage) {
        return byStorage.get(storage);
    }

    /** This many are in the list. */
    int visible() {
        return visible;
    }

    /** A single chest is shown completely, all together are sorted again and without gaps. */
    void show(int openTab) {
        List<StorageSlot> list = openTab == CombinedStorage.NONE ? occupiedOnes() : new ArrayList<>(of(openTab));
        for (StorageSlot slot : all) slot.hide();
        visible = 0;
        for (StorageSlot slot : list) slot.show(visible++);
    }

    private List<StorageSlot> occupiedOnes() {
        List<StorageSlot> occupied = new ArrayList<>();
        for (StorageSlot slot : all) if (slot.getHasStack()) occupied.add(slot);
        occupied.sort(Comparator.comparing(Slot::getStack, ItemKind.ORDER));
        return occupied;
    }

    /** Appends slots to the list that now have something in them. Returns whether there was one. */
    boolean appendNewlyFilled() {
        int before = visible;
        for (List<StorageSlot> slots : byStorage) {
            for (StorageSlot slot : slots) if (!slot.isVisible() && slot.getHasStack()) slot.show(visible++);
        }
        return visible > before;
    }
}
