package com.snellefiets.daywaterflows.sealing;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import com.snellefiets.daywaterflows.flow.IRuleWorld;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

/**
 * Finds where a lake is draining right now and with which blocks it can be closed most sparingly.
 * <p>
 * Around a leak the water sinks like a funnel. Whoever only puts a border at full blocks walls in the funnel in the
 * middle of the lake. That is why it is weighed up: A placed block costs as much as {@link WayOut#PRICE} steps that
 * would otherwise still run out. The cheapest is the smallest cut through all ways outwards, and that one goes through
 * the hole itself.
 * <p>
 * Does not know Minecraft, only {@link IRuleWorld}.
 */
public final class LeakRules {

    /** This many blocks for one leak, nobody places more. */
    public static final int MAX = 64;
    /** More than {@link #MAX} would be needed. */
    public static final int TOO_WIDE = -1;
    /** From here on calculating is not worth it anymore. */
    private static final int ENOUGH = (MAX + 1) * WayOut.PRICE * WayOut.FINE * 2;

    /** What has already been examined in this pass. */
    private final LongOpenHashSet done = new LongOpenHashSet();
    /** What comes out of a leak that was too wide in this pass. It is not calculated again. */
    private final LongOpenHashSet tooWide = new LongOpenHashSet();
    private final Spill spill = new Spill();

    private final BlockCache blocks = new BlockCache();
    private final Lakes lakes = new Lakes(blocks, spill.blocks());
    private final DrainingLake lake = new DrainingLake();
    private final Upstream upstream = new Upstream(blocks, lakes);
    private final MinimumCut cut = new MinimumCut();
    private final WayOut wayOut = new WayOut(blocks, lakes, lake, cut);
    private final SeepLeaks seepLeaks;
    private final LongArrayList border = new LongArrayList();

    /** @param distance so many blocks with gaps in a row let something through */
    public LeakRules(int distance) {
        seepLeaks = new SeepLeaks(blocks, lakes, distance);
    }

    /** A new pass. From now on every spot may get its turn again. */
    public void begin() {
        done.clear();
        tooWide.clear();
        seepLeaks.begin();
    }

    /** The same pass, but in the meantime it has flowed on. */
    public void goOn() {
        done.clear();
    }

    /** What lay below the closed leaks has come to rest in the meantime. From now on it counts like any lake. */
    public void forgetSpill() {
        spill.forget();
    }

    /** @return x and z of the chunks in which it lies, each as a position at height 0 */
    LongSet chunksWithSpill() {
        return spill.chunks();
    }

    /**
     * Something is moving here right now. Does it come from a lake that is draining? If several leaks run together
     * here, each call finds only one. So whoever has placed the blocks asks again at the same spot.
     *
     * @return this many blocks would close it, see {@link #x}. 0 means there is nothing to do, otherwise
     *         {@link #TOO_WIDE}
     */
    public int search(IRuleWorld world, int x, int y, int z) {
        long start = CoordinatePacker.pack(x, y, z);
        border.clear();
        if (done.contains(start)) {
            return 0;
        }
        look(world);
        int needed = searchHole(start);
        if (needed == 0) {
            needed = seepLeaks.search(world, start, border);
        }
        if (needed <= 0) {
            done.add(start);
        }
        spill.addAll(lakes.reachedBySpill());
        return needed;
    }

    private int searchHole(long start) {
        upstream.find(start, lake, done, tooWide);
        int needed = lake.isEmpty() ? 0 : chooseBorder();
        if (needed <= 0) {
            done.addAll(upstream.path());
        }
        if (needed == TOO_WIDE) {
            tooWide.addAll(upstream.path());
            tooWide.addAll(wayOut.spots());
        }
        return needed;
    }

    private void look(IRuleWorld world) {
        blocks.begin(world);
        lakes.begin();
    }

    /** Where the i-th block belongs. Holds until the next search. */
    public int x(int i) {
        return CoordinatePacker.unpackX(border.getLong(i));
    }

    public int y(int i) {
        return CoordinatePacker.unpackY(border.getLong(i));
    }

    public int z(int i) {
        return CoordinatePacker.unpackZ(border.getLong(i));
    }

    /** @return this many blocks it has, 0 if none is worth it, or {@link #TOO_WIDE} */
    private int chooseBorder() {
        wayOut.explore();
        if (wayOut.spots()
            .isEmpty()) {
            return 0;
        }
        if (cut.calculate(ENOUGH) >= ENOUGH) {
            return TOO_WIDE;
        }
        for (int i = 0; i < wayOut.spots()
            .size(); i++) {
            if (cut.isCut(i)) {
                border.add(
                    wayOut.spots()
                        .getLong(i));
            }
        }
        if (border.size() > MAX) {
            border.clear();
            return TOO_WIDE;
        }
        if (closesAHole()) {
            spill.begin(border, wayOut, lake.lowest());
        } else {
            border.clear();
        }
        return border.size();
    }

    /**
     * Does the new border close a hole anywhere? A ring standing freely on the ground would only lie around a heap of
     * water that is just spreading.
     */
    private boolean closesAHole() {
        for (long pos : border) {
            long below = Ways.down(pos);
            boolean goesDown = !blocks.isWall(below) && !border.contains(below);
            if (goesDown || touchesWall(pos)) {
                return true;
            }
        }
        return false;
    }

    /** At the same height, also over the corners. */
    private boolean touchesWall(long pos) {
        for (int n = 0; n < 9; n++) {
            if (blocks.isWall(Ways.move(pos, n / 3 - 1, 0, n % 3 - 1))) {
                return true;
            }
        }
        return false;
    }

    /**
     * After every leak found: Follows what has run out a bit further. Before that there must not be a new search,
     * otherwise it would take it for a lake.
     *
     * @return whether something is still missing
     */
    public boolean trace(IRuleWorld world, int amount) {
        look(world);
        boolean isMissing = spill.follow(blocks, lakes, amount);
        spill.addAll(lakes.reachedBySpill());
        return isMissing;
    }
}
