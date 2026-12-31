package com.snellefiets.daycreatures.tree;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** The way from one crown to the next without touching the ground, straight across: through leaves and over gaps. */
public final class CrownRoute {

    /** Widest gap an animal leaps over, in blocks. */
    public static final int WIDEST_GAP = 3;
    /** How high a leap rises above the straight line. */
    public static final double LEAP_HEIGHT = 0.8;

    /** So many points of a leap are looked at in each column. */
    private static final int PARTS = 8;
    private static final double ANIMAL_HEIGHT = 0.35;
    /** What a step costs, and a leap in addition to its width. A leap is always dearer than a step. */
    private static final int STEP = 1;
    private static final int LEAP = 4;
    private static final int LEAP_UP = 1;
    private static final int LEAP_DOWN = 4;
    private static final int FURTHEST = 32;
    private static final int BELOW = 6;
    private static final int ABOVE = 4;

    /** One cell on the way. */
    public static final class Spot {

        public final int x;
        public final int y;
        public final int z;
        /** Is it reached by a leap? */
        public final boolean leap;

        Spot(int x, int y, int z, boolean leap) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.leap = leap;
        }
    }

    private final BlockLook look;
    private final int[] xs;
    private final int[] zs;
    private final int columns;
    private final int lowest;
    private final int height;
    private final double columnLength;
    /** Everything is looked at once at most. */
    private final Kind[] seen;
    private final int[] cost;
    private final int[] before;
    private final boolean[] byLeap;
    private final PriorityQueue<int[]> open = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));

    private CrownRoute(BlockLook look, int x0, int y0, int z0, int x1, int y1, int z1, int steps) {
        this.look = look;
        columns = steps + 1;
        xs = new int[columns];
        zs = new int[columns];
        for (int i = 0; i < columns; i++) {
            xs[i] = x0 + (int) Math.round((x1 - x0) * (double) i / steps);
            zs[i] = z0 + (int) Math.round((z1 - z0) * (double) i / steps);
        }
        columnLength = Math.sqrt((x1 - x0) * (x1 - x0) + (z1 - z0) * (z1 - z0)) / steps;
        lowest = Math.min(y0, y1) - BELOW;
        height = Math.max(y0, y1) + ABOVE - lowest + 1;
        seen = new Kind[columns * height];
        cost = new int[columns * height];
        before = new int[columns * height];
        byLeap = new boolean[columns * height];
        Arrays.fill(cost, Integer.MAX_VALUE);
    }

    /** @return all cells after the start, the last one is the target, or {@code null} if there is no way */
    public static List<Spot> find(BlockLook look, int x0, int y0, int z0, int x1, int y1, int z1) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0));
        if (steps == 0 || steps > FURTHEST || Math.abs(y1 - y0) > FURTHEST) return null;
        return new CrownRoute(look, x0, y0, z0, x1, y1, z1, steps).search(y0, y1);
    }

    private List<Spot> search(int y0, int y1) {
        int start = index(0, y0);
        int target = index(columns - 1, y1);
        cost[start] = 0;
        before[start] = -1;
        open.add(new int[] { start, 0 });
        while (!open.isEmpty()) {
            int[] next = open.poll();
            int at = next[0];
            if (next[1] > cost[at]) continue;
            if (at == target) return way(target);
            stepOn(at);
            leapOn(at);
        }
        return null;
    }

    /** To the next cells, up or down by one block at most. */
    private void stepOn(int at) {
        int i = at / height;
        int y = lowest + at % height;
        for (int up = -1; up <= 1; up++) {
            if (up != 0 && perch(i, y + up)) reach(at, i, y + up, STEP);
            boolean corner = up == 0 || (up > 0 ? kind(i, y + 1) : kind(i + 1, y)).passable();
            if (corner && perch(i + 1, y + up)) reach(at, i + 1, y + up, STEP);
        }
    }

    /** Over each gap to the highest place behind it. */
    private void leapOn(int at) {
        int i = at / height;
        int y = lowest + at % height;
        for (int gap = 1; gap <= WIDEST_GAP && gap * columnLength <= WIDEST_GAP + 0.5; gap++) {
            int up = LEAP_UP;
            while (up >= -LEAP_DOWN && !isLeap(i, y, i + gap + 1, y + up)) up--;
            if (up >= -LEAP_DOWN) reach(at, i + gap + 1, y + up, LEAP + gap);
        }
    }

    private boolean isLeap(int i, int y, int j, int endY) {
        return perch(j, endY) && clear(i, y, j, endY);
    }

    private void reach(int from, int i, int y, int price) {
        int at = index(i, y);
        int sum = cost[from] + price;
        if (sum >= cost[at]) return;
        cost[at] = sum;
        before[at] = from;
        byLeap[at] = price >= LEAP;
        open.add(new int[] { at, sum });
    }

    private List<Spot> way(int target) {
        List<Spot> way = new ArrayList<>();
        for (int at = target; before[at] >= 0; at = before[at]) {
            int i = at / height;
            int y = lowest + at % height;
            way.add(new Spot(xs[i], y, zs[i], byLeap[at]));
            int last = before[at] / height;
            int lastY = lowest + before[at] % height;
            // Straight on it would cut the edge of a log: first over it and then down, or first up and then on
            if (byLeap[at] || i == last || y == lastY || kind(y < lastY ? last : i, Math.min(y, lastY)).passable()) {
                continue;
            }
            int over = y < lastY ? i : last;
            way.add(new Spot(xs[over], Math.max(y, lastY), zs[over], byLeap[at]));
        }
        Collections.reverse(way);
        return way;
    }

    /** Can an animal be here? In leaves, or on top of leaves and branches. */
    private boolean perch(int i, int y) {
        Kind here = kind(i, y);
        if (here == Kind.LEAVES) return true;
        if (here != Kind.FREE) return false;
        Kind below = kind(i, y - 1);
        return below == Kind.LEAVES || below == Kind.WOOD;
    }

    /**
     * Is nothing in the way of the animal while it flies? The straight line also leads through columns beside the way.
     */
    private boolean clear(int i, int y, int j, int endY) {
        int parts = (j - i) * PARTS;
        for (int k = 1; k < parts; k++) {
            double t = (double) k / parts;
            int x = (int) Math.floor(xs[i] + 0.5 + t * (xs[j] - xs[i]));
            int z = (int) Math.floor(zs[i] + 0.5 + t * (zs[j] - zs[i]));
            double feet = y + t * (endY - y) + 4 * LEAP_HEIGHT * t * (1 - t);
            boolean isFree = look.kind(x, (int) Math.floor(feet), z)
                .passable()
                && look.kind(x, (int) Math.floor(feet + ANIMAL_HEIGHT), z)
                    .passable();
            if (!isFree) return false;
        }
        return true;
    }

    private int index(int i, int y) {
        return i * height + y - lowest;
    }

    private Kind kind(int i, int y) {
        if (i < 0 || i >= columns || y < lowest || y >= lowest + height) return Kind.UNKNOWN;
        int at = index(i, y);
        if (seen[at] == null) seen[at] = look.kind(xs[i], y, zs[i]);
        return seen[at];
    }
}
