package com.snellefiets.daycreatures.tree;

import java.util.ArrayList;
import java.util.List;

import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** Recognizes trees: a trunk on natural ground with leaves on top. */
public final class TreeReader {

    /** Animals do not climb higher than this above the ground. */
    public static final int HIGHEST_CLIMB = 24;

    private static final int DEEPEST_LOOK = 96;
    private static final int TRUNK_SEARCH = 4;
    private static final int THICKEST_TRUNK = 36;
    private static final int SHORTEST_TRUNK = 3;
    /** So far below the first log it looks for the ground. */
    private static final int ROOTS = 4;
    private static final int FEWEST_LEAVES = 3;
    // How far the foot of a lane may be above or below the lowest log
    private static final int HIGHEST_FOOT = 2;
    private static final int LOWEST_FOOT = 3;
    /** A lane shorter than this leads nowhere. */
    private static final int LOWEST_CLIMB = 2;
    private static final int MOST_LEAVES_ON_TOP = 4;
    private static final int MOST_LEAVES_BESIDE = 8;
    private static final int[][] SIDES = { { 0, 1 }, { -1, 0 }, { 0, -1 }, { 1, 0 } };

    /** Columns to look for a trunk in, as x and z from the crown, the closest ones first. */
    private static final List<int[]> AROUND = Columns.around(TRUNK_SEARCH);
    /** So many trunks that belong to no tree, then it is a building. */
    private static final int MOST_TRIES = 4;

    private TreeReader() {}

    /** The tree whose crown is above this column, or {@code null}. */
    public static Tree under(BlockLook look, int x, int z) {
        int top = look.top(x, z);
        if (top <= BlockLook.BOTTOM || look.kind(x, top, z) != Kind.LEAVES) return null;
        int ground = top;
        int lowest = Math.max(BlockLook.BOTTOM + 1, top - DEEPEST_LOOK);
        while (ground >= lowest && look.kind(x, ground, z)
            .partOfTree()) {
            ground--;
        }
        if (ground < lowest) return null;
        int tries = 0;
        for (int[] column : AROUND) {
            int log = log(look, x + column[0], ground, z + column[1]);
            if (log == BlockLook.NOWHERE) continue;
            Tree tree = from(look, x + column[0], log, z + column[1]);
            if (tree != null) return tree;
            if (++tries >= MOST_TRIES) return null;
        }
        return null;
    }

    /** The highest log right above this ground, which may be one block higher or lower over there. */
    private static int log(BlockLook look, int x, int ground, int z) {
        for (int y = ground + 2; y >= ground; y--) if (look.kind(x, y, z) == Kind.WOOD) return y;
        return BlockLook.NOWHERE;
    }

    /** The tree this log near the ground belongs to, or {@code null} if it is none, for example a wall or a stump. */
    public static Tree from(BlockLook look, int x, int y, int z) {
        int base = lowest(look, x, y, z);
        if (base == BlockLook.NOWHERE) return null;
        List<int[]> trunk = trunk(look, x, base + 1, z);
        if (trunk == null) return null;
        int[] corner = corner(look, trunk, base + 1);
        boolean isCorner = corner[0] == x && corner[1] == z;
        return isCorner ? read(look, new int[] { x, base, z }, trunk) : from(look, corner[0], base + 1, corner[1]);
    }

    /** The lowest log below this one, if it stands on natural ground. */
    private static int lowest(BlockLook look, int x, int y, int z) {
        if (look.kind(x, y, z) != Kind.WOOD) return BlockLook.NOWHERE;
        int lowest = y;
        while (y - lowest < ROOTS && look.kind(x, lowest - 1, z) == Kind.WOOD) lowest--;
        Kind ground = look.kind(x, lowest - 1, z);
        return ground == Kind.SOIL || ground == Kind.SOFT ? lowest : BlockLook.NOWHERE;
    }

    /** The same log from wherever one finds the tree, so that it is always the same tree in the same chunk. */
    private static int[] corner(BlockLook look, List<int[]> trunk, int y) {
        int[] corner = null;
        for (int[] log : trunk) {
            boolean isFirst = corner == null || log[0] < corner[0] || log[0] == corner[0] && log[1] < corner[1];
            if (isFirst && lowest(look, log[0], y, log[1]) != BlockLook.NOWHERE) corner = log;
        }
        return corner;
    }

    /**
     * @param first x, y and z of the log it gets its name from
     * @param trunk all logs of its second level
     */
    private static Tree read(BlockLook look, int[] first, List<int[]> trunk) {
        int base = first[1];
        int[] tallest = null;
        int trunkTop = BlockLook.BOTTOM;
        double middleX = 0;
        double middleZ = 0;
        for (int[] log : trunk) {
            int top = base + 1;
            while (top - base < DEEPEST_LOOK && look.kind(log[0], top + 1, log[1]) == Kind.WOOD) top++;
            if (top > trunkTop) {
                trunkTop = top;
                tallest = log;
            }
            middleX += (log[0] + 0.5) / trunk.size();
            middleZ += (log[1] + 0.5) / trunk.size();
        }
        if (trunkTop - base + 1 < SHORTEST_TRUNK || !hasLeaves(look, tallest[0], trunkTop, tallest[1])) return null;

        List<Lane> lanes = new ArrayList<>();
        for (int[] log : trunk) {
            for (int[] side : SIDES) {
                if (contains(trunk, log[0] + side[0], log[1] + side[1])) continue;
                Lane lane = lane(look, log[0], base, log[1], side);
                if (lane != null) lanes.add(lane);
            }
        }
        return lanes.isEmpty() ? null : new Tree(first[0], base, first[2], middleX, middleZ, lanes);
    }

    /** All logs of this level that touch each other, or {@code null} if there are too many or none. */
    private static List<int[]> trunk(BlockLook look, int x, int y, int z) {
        if (look.kind(x, y, z) != Kind.WOOD) return null;
        List<int[]> trunk = new ArrayList<>();
        trunk.add(new int[] { x, z });
        for (int i = 0; i < trunk.size(); i++) {
            int[] log = trunk.get(i);
            for (int[] side : SIDES) {
                int nx = log[0] + side[0];
                int nz = log[1] + side[1];
                if (contains(trunk, nx, nz) || look.kind(nx, y, nz) != Kind.WOOD) continue;
                trunk.add(new int[] { nx, nz });
                if (trunk.size() > THICKEST_TRUNK) return null;
            }
        }
        return trunk;
    }

    private static boolean contains(List<int[]> trunk, int x, int z) {
        for (int[] log : trunk) if (log[0] == x && log[1] == z) return true;
        return false;
    }

    private static boolean hasLeaves(BlockLook look, int x, int top, int z) {
        int leaves = 0;
        for (int y = top + 2; y >= top - 1; y--) leaves += leaves(look, x, y, z);
        return leaves >= FEWEST_LEAVES;
    }

    /** How many are around this place, on one level. */
    private static int leaves(BlockLook look, int x, int y, int z) {
        int leaves = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) if (look.kind(x + dx, y, z + dz) == Kind.LEAVES) leaves++;
        }
        return leaves;
    }

    /** The way up on this side of a log, or {@code null} if there is none. */
    private static Lane lane(BlockLook look, int logX, int base, int logZ, int[] side) {
        int x = logX + side[0];
        int z = logZ + side[1];
        int bottom = foot(look, x, base, z);
        if (bottom == BlockLook.NOWHERE) return null;
        int top = bottom;
        while (goesOn(look, x, top + 1, z) && top + 1 - bottom <= HIGHEST_CLIMB
            && !isAboveTheTrunk(look, new int[] { x, z }, base, top + 1, side)) {
            top++;
        }
        if (top - bottom < LOWEST_CLIMB) return null;
        Lane bark = new Lane(x, z, -side[0], -side[1], bottom, top);
        Kind above = look.kind(x, top + 1, z);
        if (above == Kind.WOOD) return aroundBranch(look, bark);
        boolean isTooHigh = !above.passable() || top + 1 - bottom > HIGHEST_CLIMB;
        return isTooHigh ? bark : intoCrown(look, bark);
    }

    private static boolean goesOn(BlockLook look, int x, int y, int z) {
        return look.kind(x, y, z)
            .passable();
    }

    /** Is there neither bark beside this place nor a leaf in it? */
    private static boolean isAboveTheTrunk(BlockLook look, int[] at, int base, int y, int[] side) {
        boolean besideTrunk = y < base || look.kind(at[0] - side[0], y, at[1] - side[1]) == Kind.WOOD;
        return !besideTrunk && look.kind(at[0], y, at[1]) == Kind.FREE;
    }

    /** The lowest place for its feet beside a trunk, {@link BlockLook#NOWHERE} if nobody can stand there. */
    private static int foot(BlockLook look, int x, int base, int z) {
        int foot = base;
        while (foot - base <= HIGHEST_FOOT && !goesOn(look, x, foot, z)) foot++;
        while (base - foot <= LOWEST_FOOT && goesOn(look, x, foot - 1, z)) foot--;
        boolean isInReach = foot - base <= HIGHEST_FOOT && base - foot <= LOWEST_FOOT;
        boolean carries = !look.kind(x, foot - 1, z)
            .givesWay();
        return isInReach && carries ? foot : BlockLook.NOWHERE;
    }

    /** The trunk ends here. Onto the leaves on this side, or without any onto those on top of the trunk. */
    private static Lane intoCrown(BlockLook look, Lane bark) {
        int above = bark.top + 1;
        if (look.kind(bark.x, bark.top, bark.z) == Kind.LEAVES) return bark.upTo(bark.x, above, bark.z);
        int logX = bark.x + bark.toTrunkX;
        int logZ = bark.z + bark.toTrunkZ;
        int seat = above;
        while (seat - above < MOST_LEAVES_ON_TOP && look.kind(logX, seat, logZ) == Kind.LEAVES) seat++;
        return look.kind(logX, seat, logZ) == Kind.FREE ? bark.upTo(logX, seat, logZ) : bark;
    }

    /** A branch is above the lane. Up through the leaves right beside it if there are any. */
    private static Lane aroundBranch(BlockLook look, Lane bark) {
        for (int side = -1; side <= 1; side += 2) {
            int x = bark.x + side * bark.toTrunkZ;
            int z = bark.z + side * bark.toTrunkX;
            if (!goesOn(look, x, bark.top, z)) continue;
            int leaves = bark.top;
            while (leaves - bark.top < MOST_LEAVES_BESIDE && look.kind(x, leaves + 1, z) == Kind.LEAVES) leaves++;
            boolean isSeat = look.kind(x, leaves, z) == Kind.LEAVES && look.kind(x, leaves + 1, z) == Kind.FREE;
            if (isSeat) return bark.upTo(x, leaves + 1, z);
        }
        return bark;
    }
}
