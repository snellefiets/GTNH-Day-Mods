package com.snellefiets.daywaterflows.flow;

import java.util.ArrayDeque;
import java.util.function.BooleanSupplier;

/**
 * Borders between two chunks at which someone has waited and at which it goes on now. At deep water there are thousands
 * of blocks. So each one is looked through in small pieces, and it stays marked until the last one.
 */
final class ChunkBorders {

    /** Wakes at this side of the chunk what can flow now. A section is 16 blocks high. */
    @FunctionalInterface
    interface Waker {

        void wake(ChunkData data, int side, int section);
    }

    static final int SECTIONS = 16;

    private static final class Border {

        private final ChunkData data;
        private final int side;
        private final ChunkData neighbor;
        /** Alternately here and on the other side, from bottom to top. */
        private int piece;

        private Border(ChunkData data, int side, ChunkData neighbor) {
            this.data = data;
            this.side = side;
            this.neighbor = neighbor;
        }

        private boolean touches(ChunkData one) {
            return data == one || neighbor == one;
        }
    }

    private final Waker waker;
    private final BooleanSupplier timeUp;
    private final ArrayDeque<Border> pending = new ArrayDeque<>();

    ChunkBorders(Waker waker, BooleanSupplier timeUp) {
        this.waker = waker;
        this.timeUp = timeUp;
    }

    /** If it already has its turn, it starts over. Maybe more may flow there now than just before. */
    void open(ChunkData data, int side, ChunkData neighbor) {
        pending.removeIf(border -> border.touches(data) && border.touches(neighbor));
        pending.add(new Border(data, side, neighbor));
    }

    /** The chunk is being unloaded. The border is still marked, so it goes on when the chunk comes back. */
    void forget(ChunkData gone) {
        pending.removeIf(border -> border.touches(gone));
    }

    void tick() {
        while (!pending.isEmpty() && !timeUp.getAsBoolean()) {
            advance(pending.peek());
        }
    }

    private void advance(Border border) {
        int opposite = Sides.opposite(border.side);
        int section = border.piece / 2;
        if (border.piece % 2 == 0) {
            waker.wake(border.data, border.side, section);
        } else {
            waker.wake(border.neighbor, opposite, section);
        }
        border.piece++;
        if (border.piece == 2 * SECTIONS) {
            pending.remove();
            // If one of them still lacks sealing for something that is standing still right now, this one keeps waiting
            if (border.data.isReady() && border.neighbor.isReady()) {
                border.data.stopWaitingAt(border.side);
                border.neighbor.stopWaitingAt(opposite);
            }
        }
    }
}
