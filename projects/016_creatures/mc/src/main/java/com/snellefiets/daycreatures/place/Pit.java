package com.snellefiets.daycreatures.place;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** Everything an animal gets to on foot from one point. If that is only a small place, it is a pit. */
public final class Pit {

    // In blocks
    /** Whoever gets this far is out in the open. */
    private static final int OPEN = 16;
    /** Deeper than this Minecraft lets no animal jump. */
    private static final int DEEPEST_JUMP = 3;
    private static final int HIGHEST_WALL = 8;

    private static final int MOST_CELLS = 600;
    private static final int WALLS_TO_TRY = 4;
    private static final int[][] SIDES = { { 1, 0 }, { 0, 1 }, { -1, 0 }, { 0, -1 } };

    /** The way out: along the ground to a wall, up there, and one step further. */
    public static final class Exit {

        /** Cells on the ground as x, y and z. At the last one it climbs. */
        public final List<int[]> way;
        public final int toWallX;
        public final int toWallZ;
        /** The cell on top of the wall. */
        public final int top;

        private Exit(List<int[]> way, int[] side, int top) {
            this.way = way;
            toWallX = side[0];
            toWallZ = side[1];
            this.top = top;
        }

        private int[] foot() {
            return way.get(way.size() - 1);
        }

        private int length() {
            return way.size() + 2 * (top - foot()[1]);
        }
    }

    private final BlockLook look;
    private final int startX;
    private final int startZ;
    /** Each cell with the one it was reached from. */
    private final Map<Long, int[]> before = new LinkedHashMap<>();
    private final Deque<int[]> open = new ArrayDeque<>();
    private final List<int[]> cells = new LinkedList<>();
    /** There is water or mud where it is, so its way leads over that too. */
    private final boolean swims;
    private boolean leadsOut;

    private Pit(BlockLook look, int x, int y, int z) {
        this.look = look;
        startX = x;
        startZ = z;
        int surface = y;
        while (swallows(x, surface, z)) surface++;
        swims = swallows(x, surface - 1, z);
        reach(new int[] { x, surface, z }, null);
        while (!open.isEmpty() && !leadsOut) {
            int[] at = open.remove();
            cells.add(at);
            for (int[] side : SIDES) step(at, side);
        }
    }

    /** Would an animal that stands here never get away again on foot? */
    public static boolean isTrap(BlockLook look, int x, int y, int z) {
        return !new Pit(look, x, y, z).leadsOut;
    }

    /** @return {@code null} if this is no pit, or if there is no wall an animal could climb */
    public static Exit exit(BlockLook look, int x, int y, int z) {
        Pit pit = new Pit(look, x, y, z);
        return pit.leadsOut ? null : pit.exit();
    }

    private void step(int[] at, int[] side) {
        int x = at[0] + side[0];
        int z = at[2] + side[1];
        int y = at[1];
        if (!isFree(x, y, z)) {
            if (isFree(x, y + 1, z) && isFree(at[0], y + 1, at[2])) reach(new int[] { x, y + 1, z }, at);
            return;
        }
        int lowest = y - DEEPEST_JUMP;
        while (y > lowest && isFree(x, y - 1, z)) y--;
        if (!isFree(x, y - 1, z)) reach(new int[] { x, y, z }, at);
    }

    private boolean isFree(int x, int y, int z) {
        return look.kind(x, y, z)
            .passable();
    }

    private boolean swallows(int x, int y, int z) {
        return look.kind(x, y, z)
            .swallows();
    }

    private void reach(int[] cell, int[] from) {
        Kind ground = look.kind(cell[0], cell[1] - 1, cell[2]);
        // Nobody knows what is out there, so it may well be a way out
        leadsOut |= ground == Kind.UNKNOWN;
        boolean carries = !ground.givesWay() || swims && ground.swallows();
        if (!carries || before.containsKey(key(cell))) return;
        before.put(key(cell), from);
        open.add(cell);
        int far = Math.max(Math.abs(cell[0] - startX), Math.abs(cell[2] - startZ));
        leadsOut |= far >= OPEN || before.size() >= MOST_CELLS;
    }

    private static long key(int[] cell) {
        return (cell[0] & 0x3FFFFFFL) << 38 | (cell[2] & 0x3FFFFFFL) << 12 | cell[1] & 0xFFF;
    }

    /** The closest wall that really leads out, otherwise the highest: from there it goes on. */
    private Exit exit() {
        PriorityQueue<Exit> exits = new PriorityQueue<>(Comparator.comparingInt(Exit::length));
        for (int[] cell : cells) {
            for (int[] side : SIDES) {
                int top = topOfWall(cell, side);
                if (top != BlockLook.NOWHERE) exits.add(new Exit(wayTo(cell), side, top));
            }
        }
        Exit highest = null;
        Set<Long> tried = new HashSet<>();
        while (tried.size() < WALLS_TO_TRY && !exits.isEmpty()) {
            Exit exit = exits.remove();
            int[] top = { exit.foot()[0] + exit.toWallX, exit.top, exit.foot()[2] + exit.toWallZ };
            if (!tried.add(key(top))) continue;
            if (!isTrap(look, top[0], top[1], top[2])) return exit;
            if (highest == null || exit.top > highest.top) highest = exit;
        }
        return highest;
    }

    /** The first free cell above the wall, or NOWHERE if it is too high, has holes or ends under a roof. */
    private int topOfWall(int[] cell, int[] side) {
        int x = cell[0] + side[0];
        int z = cell[2] + side[1];
        for (int up = 0; up <= HIGHEST_WALL; up++) {
            int y = cell[1] + up;
            if (look.kind(cell[0], y, cell[2]) != Kind.FREE) return BlockLook.NOWHERE;
            Kind wall = look.kind(x, y, z);
            if (wall == Kind.FREE) return up > 1 && !Shelter.covered(look, x, y, z) ? y : BlockLook.NOWHERE;
            if (wall != Kind.SOIL && wall != Kind.SOLID && wall != Kind.WOOD) return BlockLook.NOWHERE;
        }
        return BlockLook.NOWHERE;
    }

    private List<int[]> wayTo(int[] cell) {
        LinkedList<int[]> way = new LinkedList<>();
        for (int[] at = cell; at != null; at = before.get(key(at))) way.addFirst(at);
        return Collections.unmodifiableList(way);
    }
}
