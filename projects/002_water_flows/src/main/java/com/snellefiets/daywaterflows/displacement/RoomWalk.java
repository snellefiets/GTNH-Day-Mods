package com.snellefiets.daywaterflows.displacement;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import com.snellefiets.daywaterflows.flow.IRuleWorld;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

/** One search of {@link RoomSearch}. It fills every place it finds until nothing is left. */
final class RoomWalk {

    /** Inserts something or only pretends to. */
    interface IPlacement {

        /** @return steps that did not fit in */
        int insert(int x, int y, int z, int steps);
    }

    private final IRuleWorld world;
    private final IPlacement placement;
    private final int x;
    private final int y;
    private final int z;
    /** Had their turn. Pretending changes nothing in the world, so each place may only be asked once. */
    private final LongOpenHashSet filled = new LongOpenHashSet();
    private int leftover;

    RoomWalk(IRuleWorld world, IPlacement placement, int x, int y, int z, int steps) {
        this.world = world;
        this.placement = placement;
        this.x = x;
        this.y = y;
        this.z = z;
        leftover = steps;
    }

    int leftover() {
        return leftover;
    }

    void fillStart() {
        if (world.level(x, y, z) != IRuleWorld.WALL) {
            fill(x, y, z);
        }
    }

    /** Only for places without a wall. */
    private void fill(int hereX, int hereY, int hereZ) {
        if (leftover > 0 && filled.add(CoordinatePacker.pack(hereX, hereY, hereZ))) {
            leftover = placement.insert(hereX, hereY, hereZ, leftover);
        }
    }

    /**
     * The blocks right around a place above the start, the lowest layer first. Only those that liquid can reach
     * without leaving them.
     *
     * @param highestLayer 1 with the layer above, 0 without it
     */
    void fillAround(int height, int highestLayer) {
        if (leftover == 0) {
            return;
        }
        int reached = Surroundings.reached(freeAround(height, highestLayer));
        for (int block : Surroundings.IN_ORDER) {
            if (block != Surroundings.MIDDLE && (reached & 1 << block) != 0) {
                fill(x + Surroundings.x(block), height + Surroundings.y(block), z + Surroundings.z(block));
            }
        }
    }

    private int freeAround(int height, int highestLayer) {
        int free = 0;
        for (int block : Surroundings.IN_ORDER) {
            if (block != Surroundings.MIDDLE && Surroundings.y(block) <= highestLayer
                && world.level(x + Surroundings.x(block), height + Surroundings.y(block), z + Surroundings.z(block))
                    != IRuleWorld.WALL) {
                free |= 1 << block;
            }
        }
        return free;
    }

    /** The height of the topmost full block straight up. What was just filled up counts as full. */
    int surface() {
        int height = y;
        while (leftover > 0 && isFull(height + 1)) {
            height++;
        }
        return height;
    }

    private boolean isFull(int height) {
        return world.level(x, height, z) == IRuleWorld.FULL || filled.contains(CoordinatePacker.pack(x, height, z));
    }

    /**
     * Goes across the faces through everything that is free or holds the same liquid. The nearest first, and among
     * those the lowest.
     *
     * @param height it also starts from here, straight above the start
     * @param sides  how many of the directions it may take
     * @param limit  it looks at this many blocks at most
     */
    void goFurther(int height, int sides, int limit) {
        LongArrayFIFOQueue open = new LongArrayFIFOQueue();
        LongOpenHashSet seen = new LongOpenHashSet();
        open.enqueue(CoordinatePacker.pack(x, y, z));
        seen.add(CoordinatePacker.pack(x, y, z));
        if (seen.add(CoordinatePacker.pack(x, height, z))) {
            open.enqueue(CoordinatePacker.pack(x, height, z));
        }
        int mayEnter = limit;
        while (!open.isEmpty() && leftover > 0 && mayEnter > 0) {
            mayEnter -= enterAround(open, seen, sides, mayEnter);
        }
    }

    /** @return this many places it has entered from the first one in the queue */
    private int enterAround(LongArrayFIFOQueue open, LongOpenHashSet seen, int sides, int max) {
        long from = open.dequeueLong();
        int entered = 0;
        for (int side = 0; side < sides && leftover > 0 && entered < max; side++) {
            long to = RoomSearch.beside(from, side);
            if (seen.add(to) && enter(to)) {
                entered++;
                open.enqueue(to);
            }
        }
        return entered;
    }

    /** @return {@code false} if there is a wall. Otherwise it is as full as possible now */
    private boolean enter(long pos) {
        int hereX = CoordinatePacker.unpackX(pos);
        int hereY = CoordinatePacker.unpackY(pos);
        int hereZ = CoordinatePacker.unpackZ(pos);
        int level = world.level(hereX, hereY, hereZ);
        if (RoomSearch.hasRoomIn(level)) {
            fill(hereX, hereY, hereZ);
        }
        return level != IRuleWorld.WALL;
    }
}
