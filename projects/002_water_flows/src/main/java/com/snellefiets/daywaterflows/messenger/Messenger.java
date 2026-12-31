package com.snellefiets.daywaterflows.messenger;

/**
 * Sets off from a block that is not full and goes far through connected liquid. The first place that is clearly fuller
 * shares with the start. All of that happens in small pieces, so that it can be interrupted at any time.
 */
final class Messenger {

    /** In a world where everything is full it would look for a start forever. */
    private static final int MAX_LOOKS = 1024;

    private final IStarts starts;
    private final Orders orders;
    private int startsLeft;
    private int looksLeft = MAX_LOOKS;
    /** The lowest one so far. {@code null} if there was none yet. */
    private Start start;
    /** {@code null} as long as it still looks for a start. */
    private IWay way;
    /** {@code null} as long as nothing has been found. */
    private RingSharing sharing;

    /** @param choice it compares this many starts and takes the lowest */
    Messenger(IStarts starts, Orders orders, int choice) {
        this.starts = starts;
        this.orders = orders;
        startsLeft = choice;
    }

    /**
     * One small piece of work.
     *
     * @return {@code false} if it is done
     */
    boolean goOn() {
        if (sharing != null) {
            return sharing.goOn();
        }
        return way == null ? lookForStart() : walk();
    }

    private boolean lookForStart() {
        Start found = starts.pick();
        if (found != null) {
            startsLeft--;
            if (start == null || found.level < start.level) {
                start = found;
            }
        }
        looksLeft--;
        if (startsLeft > 0 && looksLeft > 0) {
            return true;
        }
        if (start == null) {
            return false;
        }
        way = orders.strategy.from(start.surface, start.x, start.z);
        return true;
    }

    private boolean walk() {
        if (way.gone() >= orders.distance || !way.goOn()) {
            return false;
        }
        if (orders.rule.isEnough(start.level, start.surface.level(way.x(), way.z()))) {
            sharing = new RingSharing(
                start.surface,
                orders.rule,
                new RingWalk(start.surface, start.x, start.z, orders.rings),
                new RingWalk(start.surface, way.x(), way.z(), orders.rings));
        }
        return true;
    }

    boolean hasStart() {
        return way != null;
    }

    boolean isSharing() {
        return sharing != null;
    }

    /** So many steps came from far away. */
    int moved() {
        return sharing == null ? 0 : sharing.moved();
    }
}
