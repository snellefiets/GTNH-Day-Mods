package com.snellefiets.daycreatures.swim;

import com.snellefiets.daycreatures.place.Shelter;
import com.snellefiets.daycreatures.place.Shore;
import com.snellefiets.daycreatures.place.Waters;
import com.snellefiets.daycreatures.place.Waters.Way;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.WaterLook;

/** A way over land and water, one stage after the other. It only says where to, others walk and swim. */
public final class Crossing {

    /** What it does next. */
    public enum Kind {
        /** Over land, to x and z. */
        WALK,
        /** From land into the water, to x, the surface and z. */
        ENTER,
        /** At the surface, to x and z. */
        SWIM,
        /** Out of the water, to x, y and z for the feet. */
        LAND,
        /** In the water, and there is no bank to get out. */
        STUCK
    }

    public static final class Stage {

        public final Kind kind;
        public final double[] to;

        private Stage(Kind kind, double[] to) {
            this.kind = kind;
            this.to = to;
        }
    }

    // In blocks
    private static final double LONGEST = 16;
    /** For less it does not swim along a bank. */
    private static final double SHORTEST_SWIM = 2;
    /** A stage that did not bring it closer by this much led nowhere. */
    private static final double PROGRESS = 1;
    private static final int SEES_LAND = 24;

    private static final int DIRECTIONS = 16;
    private static final int MOST_FAILURES = 4;

    private final WaterLook look;
    private final Waters waters;
    private double closest = Double.MAX_VALUE;
    private int failures;

    public Crossing(WaterLook look, Waters waters) {
        this.look = look;
        this.waters = waters;
    }

    /**
     * Asked before each stage.
     *
     * @param distance to the goal
     * @return has it tried often enough without getting any closer?
     */
    public boolean givesUp(double distance) {
        failures = distance > closest - PROGRESS ? failures + 1 : 0;
        closest = Math.min(closest, distance);
        return failures > MOST_FAILURES;
    }

    /**
     * @param feet x, y and z
     * @param goal x and z
     */
    public Stage onLand(double[] feet, double[] goal) {
        double distance = distance(feet, goal);
        double length = Math.min(LONGEST, distance);
        double dx = (goal[0] - feet[0]) / distance;
        double dz = (goal[1] - feet[2]) / distance;
        double[] water = firstWater(feet, dx, dz, length);
        if (water != null) return new Stage(Kind.ENTER, water);
        return new Stage(Kind.WALK, new double[] { feet[0] + dx * length, feet[2] + dz * length });
    }

    /** Follows the ground up and down, so that a lake above a cave or below a cliff is not on the way. */
    private double[] firstWater(double[] feet, double dx, double dz, double length) {
        double ground = feet[1];
        for (double way = 1; way <= length; way++) {
            double x = feet[0] + dx * way;
            double z = feet[2] + dz * way;
            double surface = waters.onTop(x, z);
            if (Waters.isBeside(ground, surface) && waters.isSwimmable(x, surface, z)) {
                return new double[] { x, surface, z };
            }
            int next = Shelter.surface(look, (int) Math.floor(x), (int) Math.floor(z));
            if (next != BlockLook.NOWHERE && Waters.isBeside(ground, next)) ground = next;
        }
        return null;
    }

    /**
     * As close as it gets without leaving the water, and from there ashore.
     *
     * @param here x, the surface and z
     * @param goal x and z
     */
    public Stage inWater(double[] here, double[] goal) {
        double[] there = closestInWater(here, goal);
        if (there != null) return new Stage(Kind.SWIM, there);
        double[] land = Shore.towards(look, here, goal, SEES_LAND);
        return new Stage(land == null ? Kind.STUCK : Kind.LAND, land);
    }

    private double[] closestInWater(double[] here, double[] goal) {
        double ahead = Math.atan2(goal[1] - here[2], goal[0] - here[0]);
        double distance = distance(here, goal);
        double least = distance - SHORTEST_SWIM;
        double[] best = null;
        for (int i = 0; i < DIRECTIONS; i++) {
            double angle = ahead + Math.PI * 2 * i / DIRECTIONS;
            double open = waters.open(here, angle, i == 0 ? Math.min(LONGEST, distance) : LONGEST, Way.SURFACE);
            double[] there = { here[0] + Math.cos(angle) * open, here[2] + Math.sin(angle) * open };
            double left = Math.hypot(goal[0] - there[0], goal[1] - there[1]);
            if (left >= least) continue;
            least = left;
            best = there;
        }
        return best;
    }

    private static double distance(double[] from, double[] goal) {
        return Math.hypot(goal[0] - from[0], goal[1] - from[2]);
    }
}
