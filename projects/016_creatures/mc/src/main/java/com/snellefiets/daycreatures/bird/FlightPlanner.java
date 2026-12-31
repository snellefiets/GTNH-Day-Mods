package com.snellefiets.daycreatures.bird;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/**
 * Finds a way through the air that leads over everything standing below. Straight as seen from above: first up, then
 * across, then down.
 */
public final class FlightPlanner {

    static final int NOT_LOADED = BlockLook.NOWHERE;

    /** Between two points of the way, in blocks. */
    private static final double STEP = 0.5;
    /** So much room is left beside the wings, in blocks. */
    private static final double MARGIN = 0.05;
    /** Blocks up or down for each block onwards. */
    private static final double GLIDE = 0.4;
    private static final double TAKE_OFF = 1.2;
    private static final double LANDING = 2;
    /** On a short hop it does not fly higher than this part of the way. */
    private static final double HOP = 0.15;
    private static final int SMOOTHINGS = 4;

    private final BlockLook look;
    private final double halfWidth;
    private final double lift;
    private final double[] from;
    private final double[] goal;
    private final int steps;
    /** How low it may be at each point. */
    private final double[] clear;
    /** The last point in the loaded world. */
    private int last;

    private FlightPlanner(BlockLook look, BirdKind kind, double[] from, double[] goal) {
        this.look = look;
        this.from = from;
        this.goal = goal;
        double distance = Math.hypot(goal[0] - from[0], goal[2] - from[2]);
        halfWidth = kind.width / 2 + MARGIN;
        lift = Math.min(kind.lift, distance * HOP);
        steps = last = Math.max(1, (int) Math.ceil(distance / STEP));
        clear = new double[steps + 1];
        Arrays.fill(clear, BlockLook.BOTTOM);
    }

    /**
     * @param from where the feet are, x, y and z
     * @param goal where they shall be
     * @return {@code null} if there is a roof above one of the two, or if nothing is loaded there
     */
    public static FlightPath plan(BlockLook look, BirdKind kind, double[] from, double[] goal) {
        return new FlightPlanner(look, kind, from, goal).plan();
    }

    private FlightPath plan() {
        readBelow();
        boolean isCut = last < steps;
        if (last == 0 || !isOpen(from) || !isCut && !isOpen(goal)) return null;
        double[] end = isCut ? new double[] { x(last), clear[last] + lift, z(last) } : goal;
        double[] height = smooth(wanted(end[1]));
        for (double y : height) if (y > BlockLook.TOP) return null;
        List<double[]> points = new ArrayList<>(last + 3);
        points.add(from.clone());
        for (int i = 0; i <= last; i++) points.add(new double[] { x(i), height[i], z(i) });
        points.add(end.clone());
        return new FlightPath(points, Math.abs(height[0] - from[1]), Math.abs(height[last] - end[1]), isCut);
    }

    /** The cell it stands in does not count, so it gets out if somebody puts a block there. */
    private boolean isOpen(double[] feet) {
        int x = (int) Math.floor(feet[0]);
        int z = (int) Math.floor(feet[2]);
        int top = look.top(x, z);
        for (int y = (int) Math.ceil(feet[1] - 1e-3) + 1; y <= top; y++) {
            Kind kind = look.kind(x, y, z);
            if (!kind.passable() && kind != Kind.LIQUID) return false;
        }
        return true;
    }

    private void readBelow() {
        for (int i = 0; i < steps; i++) {
            double[] here = { x(i), 0, z(i) };
            double[] next = { x(i + 1), 0, z(i + 1) };
            int highest = highest(look, here, next, halfWidth);
            if (highest == NOT_LOADED) {
                last = i;
                return;
            }
            clear[i] = Math.max(clear[i], highest + 1);
            clear[i + 1] = highest + 1;
        }
    }

    /** The highest block below somebody who flies from one point to the other, or {@link #NOT_LOADED}. */
    static int highest(BlockLook look, double[] a, double[] b, double halfWidth) {
        int x1 = (int) Math.floor(Math.max(a[0], b[0]) + halfWidth);
        int z1 = (int) Math.floor(Math.max(a[2], b[2]) + halfWidth);
        int highest = BlockLook.BOTTOM;
        for (int x = (int) Math.floor(Math.min(a[0], b[0]) - halfWidth); x <= x1; x++) {
            for (int z = (int) Math.floor(Math.min(a[2], b[2]) - halfWidth); z <= z1; z++) {
                if (!look.loaded(x, z)) return NOT_LOADED;
                highest = Math.max(highest, look.top(x, z));
            }
        }
        return highest;
    }

    /** Over everything in gentle slopes, but steep right at the start and at the end. */
    private double[] wanted(double endY) {
        double step = Math.hypot(goal[0] - from[0], goal[2] - from[2]) / steps;
        double[] height = new double[last + 1];
        for (int i = 0; i <= last; i++) height[i] = clear[i] + lift;
        height[0] = Math.max(height[0], from[1]);
        height[last] = Math.max(height[last], endY);
        for (int i = 1; i <= last; i++) height[i] = Math.max(height[i], height[i - 1] - GLIDE * step);
        for (int i = last - 1; i >= 0; i--) height[i] = Math.max(height[i], height[i + 1] - GLIDE * step);
        double start = Math.max(from[1], clear[0]);
        double end = Math.max(endY, clear[last]);
        for (int i = 0; i <= last; i++) {
            double steep = Math.min(start + i * step * TAKE_OFF, end + (last - i) * step * LANDING);
            height[i] = Math.max(clear[i], Math.min(height[i], steep));
        }
        return height;
    }

    private double[] smooth(double[] height) {
        for (int pass = 0; pass < SMOOTHINGS; pass++) {
            double[] before = height.clone();
            for (int i = 1; i < last; i++) {
                height[i] = Math.max(clear[i], (before[i - 1] + 2 * before[i] + before[i + 1]) / 4);
            }
        }
        return height;
    }

    private double x(int point) {
        return from[0] + (goal[0] - from[0]) * point / steps;
    }

    private double z(int point) {
        return from[2] + (goal[2] - from[2]) * point / steps;
    }
}
