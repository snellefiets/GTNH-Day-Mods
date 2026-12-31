package com.snellefiets.daycreatures.goose;

import java.util.Random;

import com.snellefiets.daycreatures.tree.BlockLook;

/** The straight way of one flock over the land. */
public final class FlockRoute {

    // Distances in blocks
    /** It begins and ends this far away from the human it passes. */
    static final double FAR = 220;
    private static final double BESIDE = 20;
    private static final int ABOVE_GROUND = 40;
    private static final int ABOVE_EVERYTHING = 12;
    private static final int HIGHEST = BlockLook.TOP - 10;
    /** Blocks per tick, 9 per second. */
    static final double PACE = 9 / 20.0;
    /** To the side from one to the next, and back from one to the next. */
    private static final double SIDEWAYS = 1.45;
    private static final double BACK = 1.3;

    private static final int FEWEST = 7;
    private static final int MOST = 13;

    /** The point where it begins. */
    public final double x;
    public final double z;
    /** The direction, in radians, 0 is +x. */
    public final double direction;
    public final double height;
    public final int count;
    public final int seed;

    /** @param seed decides how many there are, and how they move */
    FlockRoute(double[] start, double direction, double height, int seed) {
        x = start[0];
        z = start[1];
        this.direction = direction;
        this.height = height;
        this.seed = seed;
        count = FEWEST + Math.floorMod(seed, MOST - FEWEST + 1);
    }

    /**
     * Any direction, almost straight over this point.
     *
     * @param over x, y and z
     * @return {@code null} if there is something so high on the way that there is no room above it
     */
    static FlockRoute over(BlockLook look, double[] over, Random random) {
        double direction = random.nextDouble() * 2 * Math.PI;
        double beside = (random.nextDouble() * 2 - 1) * BESIDE;
        double[] start = { over[0] - Math.cos(direction) * FAR - Math.sin(direction) * beside,
            over[2] - Math.sin(direction) * FAR + Math.cos(direction) * beside };
        int ground = look.top((int) Math.floor(over[0]), (int) Math.floor(over[2])) + 1;
        double height = Math.max(ground, over[1]) + ABOVE_GROUND;
        FlockRoute flat = new FlockRoute(start, direction, height, random.nextInt());
        double needed = flat.highestBelow(look) + 1 + ABOVE_EVERYTHING;
        if (Math.max(height, needed) > HIGHEST) return null;
        return new FlockRoute(start, direction, Math.max(height, needed), flat.seed);
    }

    private int highestBelow(BlockLook look) {
        int highest = BlockLook.BOTTOM;
        double width = SIDEWAYS * (MOST / 2) + 1;
        for (double along = -BACK * MOST / 2; along <= 2 * FAR; along++) {
            for (double side = -width; side <= width; side++) {
                double[] point = point(along, side);
                highest = Math.max(highest, look.top((int) Math.floor(point[0]), (int) Math.floor(point[1])));
            }
        }
        return highest;
    }

    /** x and z of a point so far along the way and so far to the side of it. */
    private double[] point(double along, double side) {
        double cos = Math.cos(direction);
        double sin = Math.sin(direction);
        return new double[] { x + cos * along - sin * side, z + sin * along + cos * side };
    }

    /** x, y and z of the first one after so many ticks. */
    double[] leader(double ticks) {
        double[] point = point(ticks * PACE, 0);
        return new double[] { point[0], height, point[1] };
    }

    /** How long it takes, in ticks. */
    int ticks() {
        return (int) (2 * FAR / PACE);
    }

    /**
     * The place of one goose in the V, a little uneven and always moving a bit.
     *
     * @param ticks since they set out
     * @return x, y and z, seen from the first one
     */
    public double[] place(int goose, double ticks) {
        int rank = (goose + 1) / 2;
        int side = goose % 2 == 0 ? -1 : 1;
        double time = ticks / 20;
        double along = -rank * BACK + Math.sin(time * 0.5 + goose * 3) * 0.12;
        double beside = side * rank * SIDEWAYS + Math.sin(time * 0.7 + goose) * 0.1;
        double cos = Math.cos(direction);
        double sin = Math.sin(direction);
        double up = Math.sin(time * 0.9 + goose * 2) * 0.1 + rank * 0.05;
        return new double[] { cos * along - sin * beside, up, sin * along + cos * beside };
    }
}
