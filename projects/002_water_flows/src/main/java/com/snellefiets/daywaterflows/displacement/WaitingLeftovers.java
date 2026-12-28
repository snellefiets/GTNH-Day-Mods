package com.snellefiets.daywaterflows.displacement;

import java.util.ArrayDeque;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;

import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;

import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;

/** Loaded chunks in which something has found no room. Every now and then each spot in them has its turn once. */
final class WaitingLeftovers {

    /** This often it is worth checking whether room has appeared somewhere. */
    static final int EVERY_TICKS = 5;

    private final Predicate<FlowingLiquid> isRunning;
    private final BooleanSupplier isTimeUp;
    private final ReferenceLinkedOpenHashSet<ChunkData> chunks = new ReferenceLinkedOpenHashSet<>();
    /** What still gets its turn in this round. */
    private final ArrayDeque<Section> round = new ArrayDeque<>();
    private int ticks;

    WaitingLeftovers(Predicate<FlowingLiquid> isRunning, BooleanSupplier isTimeUp) {
        this.isRunning = isRunning;
        this.isTimeUp = isTimeUp;
    }

    void add(ChunkData data) {
        chunks.add(data);
    }

    void forget(ChunkData gone) {
        chunks.remove(gone);
        round.removeIf(section -> section.data == gone);
    }

    /** Something else is running now than before. Then others have their turn too. */
    void switchOver() {
        round.clear();
    }

    /** Once per tick. What stands still waits. */
    void tick(Consumer<LeftoverSpot> action) {
        ticks++;
        if (round.isEmpty() && ticks >= EVERY_TICKS) {
            begin();
        }
        while (!round.isEmpty() && finishes(round.peek(), action)) {
            ChunkData data = round.poll().data;
            if (data.leftovers.isEmpty()) {
                chunks.remove(data);
            }
        }
    }

    private void begin() {
        ticks = 0;
        for (ChunkData data : chunks) {
            enqueue(data);
        }
    }

    private void enqueue(ChunkData data) {
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            if (isRunning.test(liquid)) {
                round.add(new Section(data, liquid));
            }
        }
    }

    private boolean finishes(Section section, Consumer<LeftoverSpot> action) {
        while (section.next < section.spots.length) {
            if (isTimeUp.getAsBoolean()) {
                return false;
            }
            action.accept(new LeftoverSpot(section.data, section.liquid, section.spots[section.next++]));
        }
        return true;
    }

    /** All leftovers of one liquid in one chunk. */
    private static final class Section {

        final ChunkData data;
        final FlowingLiquid liquid;
        final int[] spots;
        int next;

        Section(ChunkData data, FlowingLiquid liquid) {
            this.data = data;
            this.liquid = liquid;
            spots = data.leftovers.spots(liquid);
        }
    }
}
