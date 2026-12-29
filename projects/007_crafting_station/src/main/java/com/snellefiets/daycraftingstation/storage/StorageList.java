package com.snellefiets.daycraftingstation.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/** The storages around a station, each one only once, with their slots in the order of the window. */
final class StorageList {

    private static final class Entry {

        final int storage;
        final int slotInStorage;
        final RealSlot slot;
        @Nullable
        final ItemStack contents;

        Entry(int storage, int slotInStorage, RealSlot slot, @Nullable ItemStack contents) {
            this.storage = storage;
            this.slotInStorage = slotInStorage;
            this.slot = slot;
            this.contents = contents;
        }
    }

    private final List<Storage> storages = new ArrayList<>();
    private final List<CombinedStorage.Part> parts = new ArrayList<>();
    private final List<Entry> occupied = new ArrayList<>();
    private final List<Entry> free = new ArrayList<>();
    /** Two Ender Chests of the same color show the same stacks. Empty ones only have the same backing store. */
    private final Set<ItemStack> stacks = Collections.newSetFromMap(new IdentityHashMap<>());
    private final Set<Object> backingStores = Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * Asks everything first and only then adds something. If a foreign chest fails halfway, nothing of it is in here.
     */
    void add(Storage storage) {
        CombinedStorage.Part part = storage.part();
        List<Entry> filled = new ArrayList<>();
        List<Entry> empty = new ArrayList<>();
        Set<ItemStack> own = Collections.newSetFromMap(new IdentityHashMap<>());
        boolean alreadyHere = false;
        for (RealSlot slot : storage.realSlots()) {
            ItemStack contents = slot.contents();
            boolean isFilled = contents != null && contents.stackSize > 0;
            if (isFilled && (stacks.contains(contents) || !own.add(contents))) {
                alreadyHere = true;
                continue;
            }
            (isFilled ? filled : empty).add(new Entry(storages.size(), filled.size() + empty.size(), slot, contents));
        }
        // An empty drawer has no slot that could be shown
        if (filled.isEmpty() && (alreadyHere || empty.isEmpty() || !addBackingStores(storage))) return;
        storages.add(storage);
        parts.add(part);
        occupied.addAll(filled);
        free.addAll(empty);
        stacks.addAll(own);
    }

    /** Returns false if another storage already shows the same contents. */
    private boolean addBackingStores(Storage storage) {
        List<Object> own = storage.backingStores();
        if (!Collections.disjoint(backingStores, own)) return false;
        backingStores.addAll(own);
        return true;
    }

    /** Last step, once all are in it. */
    void sort() {
        occupied.sort(Comparator.comparing(entry -> entry.contents, ItemKind.ORDER));
    }

    List<Storage> storages() {
        return storages;
    }

    CombinedStorage.Part[] parts() {
        return parts.toArray(new CombinedStorage.Part[0]);
    }

    List<RealSlot> slots() {
        List<RealSlot> slots = new ArrayList<>();
        for (Entry entry : inOrder()) slots.add(entry.slot);
        return slots;
    }

    CombinedStorage.Layout layout(int openTab, int mainChest) {
        List<Entry> all = inOrder();
        int[] storageOf = new int[all.size()];
        int[] slotInStorage = new int[all.size()];
        for (int i = 0; i < storageOf.length; i++) {
            storageOf[i] = all.get(i).storage;
            slotInStorage[i] = all.get(i).slotInStorage;
        }
        return new CombinedStorage.Layout(parts(), storageOf, slotInStorage, occupied.size(), openTab, mainChest);
    }

    private List<Entry> inOrder() {
        List<Entry> all = new ArrayList<>(occupied);
        all.addAll(free);
        return all;
    }
}
