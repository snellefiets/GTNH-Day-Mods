package com.snellefiets.daywaterflows.flow;

import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.function.Predicate;

import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;

/**
 * Calculates the active blocks of one liquid in rounds: Each gets exactly one turn before the next round begins.
 * Whoever is woken in the process only takes part in the next one. A round may take several ticks. Near and far chunks
 * each have their own, because the far ones progress much more slowly.
 */
final class FlowRound {

    /** Lets a single block flow. */
    interface Calculator {

        void calculate(ChunkData data, int spot);
    }

    final FlowingLiquid liquid;
    private final Calculator calculator;
    private final Predicate<ChunkData> near;
    /** Is it still standing still in this chunk? Then everyone there waits until it goes on. */
    private final Predicate<ChunkData> resting;
    /** Chunks in which someone is waiting for the next round. */
    private final ReferenceLinkedOpenHashSet<ChunkData> waiting = new ReferenceLinkedOpenHashSet<>();
    private final Pass nearPass = new Pass(true);
    private final Pass farPass = new Pass(false);

    FlowRound(FlowingLiquid liquid, Calculator calculator, Predicate<ChunkData> near, Predicate<ChunkData> resting) {
        this.liquid = liquid;
        this.calculator = calculator;
        this.near = near;
        this.resting = resting;
    }

    void wake(ChunkData data, int spot) {
        if (data.wake(liquid, spot)) {
            waiting.add(data);
        }
    }

    /** The chunk is loaded. What was active in it when saving is active again. */
    void add(ChunkData data) {
        ActiveSpots active = data.active(liquid);
        if (active != null && active.count() > 0) {
            active.queueAll();
            waiting.add(data);
        }
    }

    /** The chunk is being unloaded. Its active blocks stay marked and are saved with it. */
    void forget(ChunkData data) {
        waiting.remove(data);
        nearPass.sections.removeIf(section -> section.data == data);
        farPass.sections.removeIf(section -> section.data == data);
    }

    void tick() {
        nearPass.ticks++;
        farPass.ticks++;
    }

    void calculateNear(TickClock clock) {
        nearPass.calculate(clock, Integer.MAX_VALUE);
    }

    /** @return this many blocks are still left of the quota */
    int calculateFar(TickClock clock, int max) {
        return farPass.calculate(clock, max);
    }

    private final class Pass {

        private final boolean isNear;
        /** What is still missing of this round. */
        final ArrayDeque<Section> sections = new ArrayDeque<>();
        int ticks;

        Pass(boolean isNear) {
            this.isNear = isNear;
        }

        int calculate(TickClock clock, int max) {
            if (sections.isEmpty() && ticks >= liquid.interval()) {
                begin();
            }
            int remaining = max;
            while (remaining > 0 && !sections.isEmpty() && !clock.isUp()) {
                Section section = sections.peek();
                if (section.isDone()) {
                    sections.poll();
                } else if (resting.test(section.data)) {
                    sections.poll();
                    section.giveBack();
                } else if (section.calculateOne()) {
                    remaining--;
                }
            }
            return remaining;
        }

        /** If nobody is waiting, it stays at the next tick. Whoever is woken then gets a turn at once. */
        private void begin() {
            if (isNear) {
                fetchBack();
            }
            for (Iterator<ChunkData> iterator = waiting.iterator(); iterator.hasNext();) {
                ChunkData data = iterator.next();
                if (near.test(data) == isNear && !resting.test(data)) {
                    iterator.remove();
                    sections.add(new Section(data));
                    ticks = 0;
                }
            }
        }

        /** If a player comes closer, nobody there waits for the slow round anymore. */
        private void fetchBack() {
            for (Iterator<Section> iterator = farPass.sections.iterator(); iterator.hasNext();) {
                Section section = iterator.next();
                if (near.test(section.data)) {
                    iterator.remove();
                    section.giveBack();
                }
            }
        }
    }

    /** The part of a round that lies in one chunk. */
    private final class Section {

        final ChunkData data;
        private final ActiveSpots active;
        private final char[] spots;
        private int next;

        Section(ChunkData data) {
            this.data = data;
            active = data.active(liquid);
            spots = active.nextRound();
        }

        boolean isDone() {
            return next == spots.length;
        }

        /** @return {@code false} if the block was not active at all anymore */
        boolean calculateOne() {
            int spot = spots[next++];
            if (!active.take(spot)) {
                return false;
            }
            calculator.calculate(data, spot);
            return true;
        }

        void giveBack() {
            for (int i = next; i < spots.length; i++) {
                active.queue(spots[i]);
            }
            waiting.add(data);
        }
    }
}
