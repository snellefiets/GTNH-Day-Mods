package com.snellefiets.daywaterflows.leveling;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import com.snellefiets.daywaterflows.flow.ChunkData;

/**
 * Goes through all columns of many chunks one after the other. It is always the turn of the chunk where nobody has been
 * for the longest time. So no column has its turn twice before all others had theirs, even if chunks come and go all
 * the time.
 */
public final class ColumnRunner {

    /** A column with liquid counts this much. A dry one counts 1. */
    public static final int WET = 16;

    public interface ColumnCheck {

        /** @return {@code true} if there is liquid in this column */
        boolean check(ChunkData data, int inChunkX, int inChunkZ);
    }

    private final ColumnCheck check;
    private final Predicate<ChunkData> isMeant;
    private final BooleanSupplier timeUp;
    private ChunkData current;
    /** Below 0 if the last column cost more than was left. That is missing the next time then. */
    private int budget;

    private ColumnRunner(ColumnCheck check, Predicate<ChunkData> isMeant, BooleanSupplier timeUp) {
        this.check = check;
        this.isMeant = isMeant;
        this.timeUp = timeUp;
    }

    /** @param timeUp does it have to stop for this tick? */
    public static ColumnRunner forWet(ColumnCheck check, BooleanSupplier timeUp) {
        return new ColumnRunner(check, data -> !data.columns.isDry(), timeUp);
    }

    /** The same through the chunks in which there was nothing the last time. */
    public static ColumnRunner forDry(ColumnCheck check, BooleanSupplier timeUp) {
        return new ColumnRunner(check, data -> data.columns.isDry(), timeUp);
    }

    /**
     * @param included also tells later on whether a chunk from {@code chunks} belongs to it
     * @return this much of the effort nobody needed
     */
    public int run(Iterable<ChunkData> chunks, Predicate<ChunkData> included, int effort) {
        budget += effort;
        while (budget > 0) {
            if (timeUp.getAsBoolean()) {
                // This is not made up for, otherwise it would pile up more and more
                budget = 0;
                return 0;
            }
            if (current == null || !isMeant.test(current) || !included.test(current)) {
                current = next(chunks, included);
            }
            if (current == null) {
                int remaining = budget;
                budget = 0;
                return remaining;
            }
            boolean wet = check.check(current, current.columns.column() & 15, current.columns.column() >> 4);
            budget -= wet ? WET : 1;
            if (current.columns.columnDone(wet)) {
                current = null;
            }
        }
        return 0;
    }

    private ChunkData next(Iterable<ChunkData> chunks, Predicate<ChunkData> included) {
        ChunkData choice = null;
        for (ChunkData data : chunks) {
            if (isMeant.test(data) && (choice == null || data.columns.visit() < choice.columns.visit())
                && included.test(data)) {
                choice = data;
            }
        }
        return choice;
    }
}
