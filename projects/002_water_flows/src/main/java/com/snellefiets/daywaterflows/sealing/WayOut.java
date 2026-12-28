package com.snellefiets.daywaterflows.sealing;

import com.snellefiets.daywaterflows.flow.IRuleWorld;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;

/**
 * Everything open to which a lake can run out: sideways and downwards, never upwards. The smallest cut through it is
 * the cheapest border.
 */
final class WayOut {

    /** Four blocks of water that would otherwise still run out are worth one placed block. */
    static final int PRICE = 4 * IRuleWorld.FULL;
    /**
     * The calculation is in eighths of a step. A block gets one cheaper per wall beside it, so at the same price the
     * hole itself wins and not the water in front of it.
     */
    static final int FINE = 8;

    private static final int MOST_OPEN = 1500;
    /** All spots together, also those in the lake. */
    private static final int MOST_SPOTS = 3000;
    /** More empty or thin spots than these count as endless. */
    private static final int MOST_THIN = 400;
    /** This far the cut may lie in the lake. */
    private static final int INTO_LAKE = 4;
    private static final int ENDLESS = 1 << 28;
    private static final int NONE = -1;

    private final BlockCache blocks;
    private final Lakes lakes;
    private final DrainingLake lake;
    private final Funnel funnel;
    private final Ponds ponds;
    private final MinimumCut cut;

    /** The lake once more, in the order in which it gets its turn. */
    private final LongArrayList sources = new LongArrayList();
    private final Long2IntOpenHashMap numbers = new Long2IntOpenHashMap();
    /** First the open ones, after that comes the edge of the lake. */
    private final LongArrayList spots = new LongArrayList();
    private int openCount;
    private int thinCount;
    /** What is already a pond again below the leak itself. */
    private final LongArrayList reachedPonds = new LongArrayList();
    /** Spots behind which it goes on too far. */
    private final LongArrayList endless = new LongArrayList();
    /** Spots behind which there is even more funnel than the calculation can hold. So lake presses on from there. */
    private final LongArrayList moreLake = new LongArrayList();

    WayOut(BlockCache blocks, Lakes lakes, DrainingLake lake, MinimumCut cut) {
        this.blocks = blocks;
        this.lakes = lakes;
        this.lake = lake;
        this.cut = cut;
        funnel = new Funnel(blocks, lakes, lake);
        ponds = new Ponds(lakes, lake);
        numbers.defaultReturnValue(NONE);
    }

    /** All spots of the cut, by their number. */
    LongArrayList spots() {
        return spots;
    }

    LongArrayList reachedPonds() {
        return reachedPonds;
    }

    boolean isOpen(long pos) {
        int number = numbers.get(pos);
        return number != NONE && number < openCount;
    }

    /** If farther down the same lake borders on the way again, it drains there too. */
    void explore() {
        clear();
        int source = 0;
        for (int i = 0; i < spots.size() || source < sources.size(); i++) {
            while (source < sources.size()) {
                leaveLake(sources.getLong(source++));
            }
            if (i < spots.size()) {
                follow(spots.getLong(i));
            }
        }
        openCount = spots.size();
        addLake();
        for (int i = 0; i < spots.size(); i++) {
            connect(i);
        }
        markEnds();
    }

    private void clear() {
        funnel.begin();
        ponds.begin();
        cut.begin();
        numbers.clear();
        spots.clear();
        thinCount = 0;
        reachedPonds.clear();
        endless.clear();
        moreLake.clear();
        sources.clear();
        sources.addAll(lake.blocks());
    }

    // Following the water ---------------------------------------------------------------------

    private void leaveLake(long pos) {
        for (int way = Ways.FIRST_SIDE; way <= Ways.DOWN; way++) {
            long there = Ways.go(pos, way);
            if (!blocks.isWall(there) && !lakes.isLake(there)) {
                flow(pos, there);
            }
        }
    }

    private void follow(long pos) {
        long above = Ways.up(pos);
        if (!meetLake(above) && funnel.refills(above)) {
            addOpen(above);
        }
        for (int way = Ways.FIRST_SIDE; way <= Ways.DOWN; way++) {
            long there = Ways.go(pos, way);
            if (!blocks.isWall(there) && !meetLake(there)) {
                flow(pos, there);
            }
        }
    }

    private void flow(long from, long there) {
        if (addOpen(there)) {
            return;
        }
        if (funnel.isThin(there)) {
            endless.add(from);
        } else if (Ways.height(there) >= lake.lowest()) {
            moreLake.add(from);
        }
    }

    /**
     * If the way comes to a piece of lake that belongs to the draining one, that drains here too from now on.
     *
     * @return whether there is any lake there
     */
    private boolean meetLake(long pos) {
        if (lake.contains(pos) || ponds.isPond(pos)) {
            return true;
        }
        if (numbers.containsKey(pos) || ponds.isLedge(pos) || !lakes.isLake(pos)) {
            return false;
        }
        Ponds.Kind kind = Ways.height(pos) >= lake.lowest() ? Ponds.Kind.SAME_LAKE : ponds.examine(pos);
        if (kind == Ponds.Kind.SAME_LAKE) {
            lake.grow(pos);
            sources.add(pos);
        } else if (kind == Ponds.Kind.POND) {
            reachedPonds.add(pos);
        }
        return kind != Ponds.Kind.LEDGE;
    }

    /** @return {@code false} if there are too many already */
    private boolean addOpen(long pos) {
        if (numbers.containsKey(pos)) {
            return true;
        }
        boolean isThin = funnel.isThin(pos);
        if (spots.size() == MOST_OPEN || isThin && thinCount == MOST_THIN) {
            return false;
        }
        thinCount += isThin ? 1 : 0;
        add(pos);
        return true;
    }

    private void add(long pos) {
        numbers.put(pos, spots.size());
        spots.add(pos);
        cut.add(PRICE * FINE - walls(pos));
    }

    /** How many of the 6 neighbors are solid. */
    private int walls(long pos) {
        int sum = 0;
        for (int way = Ways.UP; way <= Ways.DOWN; way++) {
            sum += blocks.isWall(Ways.go(pos, way)) ? 1 : 0;
        }
        return sum;
    }

    // Into the lake ---------------------------------------------------------------------------

    /**
     * The cut may also lie a few blocks into the lake. If it juts through a narrow channel into the waterfall, the
     * narrowest spot is in the channel and not outside around the waterfall.
     */
    private void addLake() {
        int start = spots.size();
        for (int i = 0; i < sources.size() && spots.size() < MOST_SPOTS; i++) {
            add(sources.getLong(i));
        }
        for (int layer = 0; layer < INTO_LAKE; layer++) {
            int end = spots.size();
            for (int i = start; i < end; i++) {
                addLakeAround(spots.getLong(i));
            }
            start = end;
        }
    }

    private void addLakeAround(long pos) {
        for (int way = Ways.UP; way <= Ways.DOWN && spots.size() < MOST_SPOTS; way++) {
            long there = Ways.go(pos, way);
            if (!numbers.containsKey(there) && lakes.isLake(there)) {
                add(there);
            }
        }
    }

    // Prices ----------------------------------------------------------------------------------

    /** Records where it goes from this spot and what it costs if it lies outside. */
    private void connect(int number) {
        long pos = spots.getLong(number);
        boolean isInLake = number >= openCount;
        for (int way = Ways.FIRST_SIDE; way <= Ways.DOWN; way++) {
            int there = numbers.get(Ways.go(pos, way));
            if (there != NONE) {
                cut.link(number, there);
            }
            if (isInLake && isPressed(Ways.comeFrom(pos, way), way)) {
                cut.source(number, ENDLESS);
            }
        }
        if (isInLake) {
            // If this piece of lake stays outside, it runs dry
            cut.source(number, blocks.level(pos) * FINE);
        } else if (funnel.loss(pos) > 0) {
            cut.loss(number, funnel.loss(pos) * FINE);
        }
    }

    /** From above or from the side the rest of the lake presses on, even where its surface is already flat. */
    private boolean isPressed(long from, int way) {
        if (numbers.containsKey(from)) {
            return false;
        }
        return way == Ways.DOWN ? funnel.refills(from) : blocks.level(from) > 0 && !funnel.isThin(from);
    }

    private void markEnds() {
        for (long pos : moreLake) {
            if (numbers.containsKey(pos)) {
                cut.source(numbers.get(pos), ENDLESS);
            }
        }
        for (long pos : endless) {
            if (numbers.containsKey(pos)) {
                cut.loss(numbers.get(pos), ENDLESS);
            }
        }
    }
}
