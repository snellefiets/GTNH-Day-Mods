package com.snellefiets.daycraftingstation.storage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

/** Notices on the server when the contents of drawers and barrels change. Their slots only ever show the next stack. */
final class BulkWatch {

    private static final int CHECK_TICKS = 10;

    private final List<BulkStorage> storages = new ArrayList<>();
    private final Consumer<List<Pile>> listener;
    @Nullable
    private List<Pile> reported;
    private int ticksToCheck;

    BulkWatch(List<Storage> all, Consumer<List<Pile>> listener) {
        for (Storage storage : all) if (storage instanceof BulkStorage bulk) storages.add(bulk);
        this.listener = listener;
    }

    void tick() {
        if (storages.isEmpty() || --ticksToCheck > 0) return;
        ticksToCheck = CHECK_TICKS;
        PileList now = new PileList();
        for (BulkStorage storage : storages) addPiles(storage, now);
        if (PileList.isSame(reported, now.piles())) return;
        reported = now.piles();
        listener.accept(reported);
    }

    /** If a block of another mod fails, the sum lacks it, but the window stays open. */
    private static void addPiles(BulkStorage storage, PileList list) {
        try {
            storage.addPiles(list);
        } catch (RuntimeException | LinkageError foreign) {
            ErrorLog.once("The sum leaves out a storage that fails", storage.blockName(), foreign);
        }
    }
}
