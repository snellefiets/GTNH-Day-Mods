package com.snellefiets.daycreatures.place;

import java.util.ArrayList;
import java.util.List;

import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** The closest dry and firm ground around an animal. */
public final class Shore {

    /** How high it gets out of the water or the mud, in blocks. */
    private static final int STEEPEST = 2;
    private static final double STEP = 0.4;
    /** So much further than to the closest bank it swims to get out on the right side, in blocks. */
    private static final int DETOUR = 4;

    private Shore() {}

    /**
     * @param from  x, y and z of its feet
     * @param range in blocks
     * @return x, y and z for the feet, {@code null} if there is only water or mud, or a wall in between
     */
    public static double[] nearest(BlockLook look, double[] from, int range) {
        double[] shore = null;
        for (int ring = 1; ring <= range && shore == null; ring++) shore = onRing(look, from, ring);
        return shore;
    }

    /**
     * Rather a bank on the side it wants to go to, even if another one is a little closer.
     *
     * @param from x, y and z of its feet
     * @param goal x and z
     * @return x, y and z for the feet, {@code null} if there is only water or mud, or a wall in between
     */
    public static double[] towards(BlockLook look, double[] from, double[] goal, int range) {
        double[] best = null;
        double shortest = Double.MAX_VALUE;
        int last = range;
        for (int ring = 1; ring <= last; ring++) {
            for (double[] land : landOn(look, from, ring)) {
                double way = Math.hypot(land[0] - from[0], land[2] - from[2])
                    + Math.hypot(goal[0] - land[0], goal[1] - land[2]);
                if (way >= shortest || !isBank(look, from, land)) continue;
                shortest = way;
                best = land;
                last = Math.min(last, ring + DETOUR);
            }
        }
        return best;
    }

    private static double[] onRing(BlockLook look, double[] from, int ring) {
        double[] shore = null;
        double shortest = Double.MAX_VALUE;
        for (double[] land : landOn(look, from, ring)) {
            double dx = Math.floor(land[0]) - Math.floor(from[0]);
            double dz = Math.floor(land[2]) - Math.floor(from[2]);
            if (dx * dx + dz * dz >= shortest || !isReached(look, from, land)) continue;
            shortest = dx * dx + dz * dz;
            shore = land;
        }
        return shore;
    }

    /** Where one can stand so many blocks around, as x, y and z for the feet. */
    private static List<double[]> landOn(BlockLook look, double[] from, int ring) {
        int x = (int) Math.floor(from[0]);
        int z = (int) Math.floor(from[2]);
        List<double[]> land = new ArrayList<>();
        for (int dx = -ring; dx <= ring; dx++) {
            int step = Math.abs(dx) == ring ? 1 : 2 * ring;
            for (int dz = -ring; dz <= ring; dz += step) {
                int ground = Shelter.surface(look, x + dx, z + dz);
                if (!isLevel(ground, from[1]) || look.kind(x + dx, ground, z + dz) != Kind.FREE) continue;
                land.add(new double[] { x + dx + 0.5, ground, z + dz + 0.5 });
            }
        }
        return land;
    }

    private static boolean isLevel(int ground, double feet) {
        return ground != BlockLook.NOWHERE && Math.abs(ground - feet) <= STEEPEST;
    }

    /** Is it water all the way to this land, without other land in between? */
    private static boolean isBank(BlockLook look, double[] from, double[] land) {
        if (!isReached(look, from, land)) return false;
        double x = land[0] - from[0];
        double z = land[2] - from[2];
        int steps = (int) Math.ceil(Math.hypot(x, z) / STEP);
        for (int i = 0; i < steps; i++) {
            int throughX = (int) Math.floor(from[0] + x * i / steps);
            int throughZ = (int) Math.floor(from[2] + z * i / steps);
            boolean isThere = throughX == Math.floor(land[0]) && throughZ == Math.floor(land[2]);
            if (!isThere && isLevel(Shelter.surface(look, throughX, throughZ), from[1])) return false;
        }
        return true;
    }

    /**
     * Is there no wall on the straight way over the water?
     *
     * @param from x, y and z
     * @param to   x, y and z
     */
    public static boolean isReached(BlockLook look, double[] from, double[] to) {
        double x = to[0] - from[0];
        double z = to[2] - from[2];
        int level = (int) Math.floor(Math.max(to[1], from[1]));
        int steps = (int) Math.ceil(Math.hypot(x, z) / STEP);
        for (int i = 0; i < steps; i++) {
            int throughX = (int) Math.floor(from[0] + x * i / steps);
            int throughZ = (int) Math.floor(from[2] + z * i / steps);
            Kind kind = look.kind(throughX, level, throughZ);
            if (!kind.passable() && !kind.swallows()) return false;
        }
        return true;
    }
}
