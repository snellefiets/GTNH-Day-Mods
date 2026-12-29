package com.snellefiets.daywaterflows.sealing;

import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.Sides;

import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

/** Tells a lake from everything else that is wet. What it has found out only holds for one search. */
final class Lakes {

    /** From this many steps on a block counts as lake if it fits all around. */
    static final int NEARLY_FULL = 6;
    /** From this many steps on the funnel around a leak is still full enough to cost nothing. */
    static final int FUNNEL = 3;
    /** Less than this in one layer is a puddle, a pipe or a jet. */
    private static final int SMALLEST_AREA = 8;
    /** This many in one layer are a lake, even if the shore is missing all around. */
    private static final int LARGE_AREA = 400;

    private static final byte UNKNOWN = 0;
    private static final byte NO_LAKE = 1;
    private static final byte LAKE = 2;

    private final BlockCache blocks;
    /** What has run out of closed leaks. */
    private final LongSet spill;
    private final Long2ByteOpenHashMap areas = new Long2ByteOpenHashMap();
    /** Areas of which a part has run out of a closed leak. It is still spreading and reaches all of them by now. */
    private final LongOpenHashSet reachedBySpill = new LongOpenHashSet();

    Lakes(BlockCache blocks, LongSet spill) {
        this.blocks = blocks;
        this.spill = spill;
    }

    void begin() {
        areas.clear();
        reachedBySpill.clear();
    }

    /** Does it come from a leak that is closed by now? */
    boolean isSpill(long pos) {
        return spill.contains(pos) || reachedBySpill.contains(pos);
    }

    /** What belongs to the spill as well, as this search has noticed. Afterwards it has to be added there. */
    LongSet reachedBySpill() {
        return reachedBySpill;
    }

    /** Full enough, resting on something and part of an area. */
    boolean isLake(long pos) {
        return isFull(pos) && carries(blocks.level(Ways.down(pos))) && isArea(pos);
    }

    /** Nearly full, or the surface above something that is nearly full. It sinks first. */
    boolean isFull(long pos) {
        int level = blocks.level(pos);
        return level >= NEARLY_FULL || level >= FUNNEL && blocks.level(Ways.down(pos)) >= NEARLY_FULL;
    }

    /** Full, and it cannot get away to any side. A jet falling through a hole can. */
    boolean isEnclosed(long pos) {
        if (!isFull(pos)) {
            return false;
        }
        for (int side = 0; side < Sides.COUNT; side++) {
            long beside = Ways.go(pos, side);
            if (!blocks.isWall(beside) && !isFull(beside)) {
                return false;
            }
        }
        return true;
    }

    private static boolean carries(int level) {
        return level == IRuleWorld.WALL || level >= NEARLY_FULL;
    }

    /**
     * A lake is an area with a shore in every layer. A jet falling through a hole is also full and stands on the pond
     * below, but it is narrow, or there is air all around.
     */
    private boolean isArea(long start) {
        if (areas.get(start) == UNKNOWN) {
            new Area(start).examine();
        }
        return areas.get(start) == LAKE;
    }

    /** Everything full that hangs together in one layer. */
    private final class Area {

        private final LongArrayList all = new LongArrayList();
        private int shore;
        private int open;
        private boolean isLarge;
        private boolean isSpilled;

        Area(long start) {
            add(start);
        }

        private void add(long pos) {
            all.add(pos);
            areas.put(pos, NO_LAKE);
        }

        void examine() {
            for (int i = 0; i < all.size() && !isLarge; i++) {
                long pos = all.getLong(i);
                isSpilled |= spill.contains(pos);
                for (int side = 0; side < Sides.COUNT; side++) {
                    look(Ways.go(pos, side));
                }
            }
            if (isLarge || all.size() >= SMALLEST_AREA && shore >= open) {
                all.forEach((long pos) -> areas.put(pos, LAKE));
                if (isSpilled) {
                    reachedBySpill.addAll(all);
                }
            }
        }

        private void look(long pos) {
            if (blocks.isWall(pos)) {
                shore++;
            } else if (!isFull(pos)) {
                open++;
            } else if (areas.get(pos) == LAKE) {
                // Hangs on an area that is already known
                isLarge = true;
            } else if (areas.get(pos) == UNKNOWN) {
                add(pos);
                isLarge |= all.size() >= LARGE_AREA;
            }
        }
    }
}
