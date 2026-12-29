package com.snellefiets.daywaterflows.flow;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

/**
 * Follows water through blocks with gaps, sideways and downwards, to the spots where it comes out. Does not know
 * Minecraft, only {@link ISides}.
 */
public final class SeepSearch {

    /** Hears about every spot behind the blocks with gaps, the nearest first. It can also be a wall. */
    public interface Visitor {

        /** @return whether that was enough */
        boolean visit(int x, int y, int z);
    }

    /** So many of them hang together at most. */
    private static final int MOST_BLOCKS = 64;

    private final int distance;
    private final LongArrayList path = new LongArrayList();
    private final LongOpenHashSet seen = new LongOpenHashSet();

    /** @param distance so many blocks with gaps in a row */
    public SeepSearch(int distance) {
        this.distance = distance;
    }

    /** Does water from here get into the block next to it, although it cannot stand there? */
    public static boolean isEntry(ISides world, int x, int y, int z, int way) {
        return world.isOpen(x + Sides.DX[way], y + Sides.DY[way], z + Sides.DZ[way], Sides.opposite(way));
    }

    /**
     * @param x         the block with gaps in which it begins, like y and z
     * @param firstSide of the four sides this one comes first
     * @return whether the visitor had enough
     */
    public boolean follow(ISides world, int x, int y, int z, int firstSide, Visitor visitor) {
        path.clear();
        seen.clear();
        add(CoordinatePacker.pack(x, y, z));
        int step = 1;
        int nextStep = path.size();
        for (int i = 0; i < path.size(); i++) {
            if (i == nextStep) {
                step++;
                nextStep = path.size();
            }
            if (step > distance) {
                return false;
            }
            if (goOn(world, path.getLong(i), firstSide, visitor)) {
                return true;
            }
        }
        return false;
    }

    private boolean goOn(ISides world, long block, int firstSide, Visitor visitor) {
        int x = CoordinatePacker.unpackX(block);
        int y = CoordinatePacker.unpackY(block);
        int z = CoordinatePacker.unpackZ(block);
        if (leave(world, x, y, z, Sides.DOWN, visitor)) {
            return true;
        }
        for (int i = 0; i < Sides.COUNT; i++) {
            if (leave(world, x, y, z, (firstSide + i) % Sides.COUNT, visitor)) {
                return true;
            }
        }
        return false;
    }

    private boolean leave(ISides world, int x, int y, int z, int way, Visitor visitor) {
        if (!world.isOpen(x, y, z, way)) {
            return false;
        }
        int thereX = x + Sides.DX[way];
        int thereY = y + Sides.DY[way];
        int thereZ = z + Sides.DZ[way];
        if (isEntry(world, x, y, z, way)) {
            add(CoordinatePacker.pack(thereX, thereY, thereZ));
            return false;
        }
        return visitor.visit(thereX, thereY, thereZ);
    }

    private void add(long block) {
        if (path.size() < MOST_BLOCKS && seen.add(block)) {
            path.add(block);
        }
    }
}
