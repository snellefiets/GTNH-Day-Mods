package com.snellefiets.daycreatures.place;

import com.snellefiets.daycreatures.tree.WaterLook;

/** Finds water to swim in. Heights are those of the world, everything else is measured in blocks. */
public final class Waters {

    /** Where somebody swims, and how far. */
    public enum Way {
        /** With the head in the air. */
        SURFACE,
        /** Only where it ends there has to be air. */
        UNDER_WATER,
        /** The same, but it ends as soon as there is any. */
        TO_THE_NEXT_AIR
    }

    public static final double NONE = Double.NEGATIVE_INFINITY;
    /** Water this deep carries a small animal. */
    public static final double SWIMMABLE = 0.8;
    /** And here it can dive. */
    public static final double DIVABLE = 1.8;

    /** Nobody looks further down or up than this. */
    private static final int HIGHEST = 64;
    /** From one step to the next the surface may be this much higher or lower, but not at a waterfall. */
    private static final double LEVEL = 0.6;
    private static final double STEP = 0.5;
    /** Just below the surface. */
    private static final double SUNK = 0.05;
    /** From the ground on a bank to the water beside it, up or down. */
    private static final double STEEPEST = 2.5;
    private static final int[][] SIDES = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };

    private final WaterLook look;

    public Waters(WaterLook look) {
        this.look = look;
    }

    /** @return how high the water stands that is here or right below, {@link #NONE} if there is none */
    public double surface(double x, double y, double z) {
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);
        int top = (int) Math.floor(y);
        if (look.water(blockX, top, blockZ) == 0) top--;
        if (look.water(blockX, top, blockZ) == 0) return NONE;
        for (int i = 0; i < HIGHEST && look.water(blockX, top + 1, blockZ) > 0; i++) top++;
        return top + look.water(blockX, top, blockZ);
    }

    /** @return the surface below the open sky, trees do not count, {@link #NONE} if there is no water */
    public double onTop(double x, double z) {
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);
        int y = look.top(blockX, blockZ);
        while (look.kind(blockX, y, blockZ)
            .partOfTree()) {
            y--;
        }
        double water = look.water(blockX, y, blockZ);
        return water == 0 ? NONE : y + water;
    }

    /** From this surface down to the ground. */
    public double depth(double x, double surface, double z) {
        int top = cell(surface);
        double depth = surface - top;
        for (int i = 1; i < HIGHEST && look.water((int) Math.floor(x), top - i, (int) Math.floor(z)) > 0; i++) depth++;
        return depth;
    }

    private static int cell(double surface) {
        return (int) Math.floor(surface - SUNK);
    }

    /** Is there neither ice nor a roof nor a lily pad right above it? */
    public boolean hasAir(double x, double surface, double z) {
        int above = cell(surface) + 1;
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);
        return look.kind(blockX, above, blockZ)
            .passable() && !look.isAfloat(blockX, above, blockZ);
    }

    public boolean isSwimmable(double x, double surface, double z) {
        return surface != NONE && depth(x, surface, z) >= SWIMMABLE;
    }

    /** Does one get from the ground at this height to the water beside it, or to the next bit of ground? */
    public static boolean isBeside(double ground, double height) {
        return Math.abs(height - ground) <= STEEPEST;
    }

    /**
     * How far it is water all along in this direction.
     *
     * @param from x, the surface and z
     * @return the distance to the last place where one can come up
     */
    public double open(double[] from, double angle, double furthest, Way way) {
        double open = 0;
        double surface = from[1];
        for (double distance = STEP; distance <= furthest; distance += STEP) {
            double x = from[0] + Math.cos(angle) * distance;
            double z = from[2] + Math.sin(angle) * distance;
            double next = surface(x, cell(surface), z);
            if (Math.abs(next - surface) > LEVEL || !isSwimmable(x, next, z)) break;
            surface = next;
            if (hasAir(x, surface, z)) {
                open = distance;
                if (way == Way.TO_THE_NEXT_AIR) break;
            } else if (way == Way.SURFACE) {
                break;
            }
        }
        return open;
    }

    /**
     * The closest water around somebody on land.
     *
     * @param feet x, y and z
     * @return x, the surface and z, {@code null} if there is none to swim in
     */
    public double[] nearest(double[] feet, int range) {
        double[] nearest = null;
        for (int ring = 0; ring <= range && nearest == null; ring++) nearest = onRing(feet, ring);
        return nearest;
    }

    private double[] onRing(double[] feet, int ring) {
        double[] nearest = null;
        double shortest = Double.MAX_VALUE;
        for (int dx = -ring; dx <= ring; dx++) {
            int step = Math.abs(dx) == ring ? 1 : Math.max(1, 2 * ring);
            for (int dz = -ring; dz <= ring; dz += step) {
                if (dx * dx + dz * dz >= shortest) continue;
                double x = Math.floor(feet[0]) + dx + 0.5;
                double z = Math.floor(feet[2]) + dz + 0.5;
                double surface = onTop(x, z);
                if (!isBeside(feet[1], surface) || !isSwimmable(x, surface, z)) continue;
                if (!hasAir(x, surface, z)) continue;
                shortest = dx * dx + dz * dz;
                nearest = new double[] { x, surface, z };
            }
        }
        return nearest;
    }

    /**
     * The last place on land on the straight way from there to the water.
     *
     * @param feet  x, y and z
     * @param water x, the surface and z
     * @return x and z
     */
    public double[] bank(double[] feet, double[] water) {
        double dx = feet[0] - water[0];
        double dz = feet[2] - water[2];
        double length = Math.hypot(dx, dz);
        for (double distance = STEP; distance < length; distance += STEP) {
            double x = water[0] + dx * distance / length;
            double z = water[2] + dz * distance / length;
            if (onTop(x, z) == NONE) return new double[] { Math.floor(x) + 0.5, Math.floor(z) + 0.5 };
        }
        return new double[] { feet[0], feet[2] };
    }

    /** Where it flows to and how strongly, as x and z. Zero in a still lake. */
    public double[] current(double x, double surface, double z) {
        double[] current = new double[2];
        for (int[] side : SIDES) {
            double there = surface(x + side[0], cell(surface), z + side[1]);
            if (there == NONE) continue;
            double drop = Math.max(-1, Math.min(1, surface - there));
            current[0] += side[0] * drop;
            current[1] += side[1] * drop;
        }
        return current;
    }
}
