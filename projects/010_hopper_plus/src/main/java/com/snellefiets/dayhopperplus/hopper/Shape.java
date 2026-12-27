package com.snellefiets.dayhopperplus.hopper;

/**
 * The boxes the Hoppy is made of, for every input and output. Each box is {x0, y0, z0, x1, y1, z1} in blocks
 * from 0 to 1, the constants here are in pixels. Sides as everywhere in Minecraft: 0 down, 1 up, 2 north, 3 south, 4
 * west, 5 east. Does without classes from
 * Minecraft, so that it can be tested automatically.
 */
public final class Shape {

    private static final double BLOCK = 16;

    private static final int OPENING = 12;
    private static final int OPENING_DEPTH = 6;
    private static final int MIDDLE = 8;
    private static final int MIDDLE_DEPTH = 12;
    private static final int SPOUT = 4;
    private static final int RIM_DEPTH = 1;
    private static final double FLOOR_THICKNESS = 0.05;

    /** Axis per side: 0 = x, 1 = y, 2 = z. */
    private static final int[] AXIS = { 1, 1, 2, 2, 0, 0 };

    private Shape() {}

    /** For the picture: four walls around the opening, middle, spout up to the {@link #rim}. */
    public static double[][] visibleBoxes(int input, int output) {
        int acrossA = (AXIS[input] + 1) % 3;
        int acrossB = (AXIS[input] + 2) % 3;
        double innerStart = start(MIDDLE);
        double innerEnd = 1 - innerStart;
        double[][] walls = new double[4][];
        for (int i = 0; i < walls.length; i++) {
            walls[i] = box(input, 0, OPENING_DEPTH, OPENING);
        }
        walls[0][acrossA + 3] = innerStart;
        walls[1][acrossA] = innerEnd;
        walls[2][acrossB + 3] = innerStart;
        walls[3][acrossB] = innerEnd;
        // The walls along B only fill the space between the other two
        for (int i = 2; i < 4; i++) {
            walls[i][acrossA] = innerStart;
            walls[i][acrossA + 3] = innerEnd;
        }
        return new double[][] { walls[0], walls[1], walls[2], walls[3], middle(input), spout(output, RIM_DEPTH) };
    }

    /**
     * What you bump into: opening, middle, spout. The opening is closed here, so that items stay in front of it, where
     * it picks them up, instead of falling in.
     */
    public static double[][] collisionBoxes(int input, int output) {
        return new double[][] { box(input, 0, OPENING_DEPTH, OPENING), middle(input), spout(output, 0) };
    }

    /** The floor inside the opening, a thin plate on top of the middle. */
    public static double[] floor(int input) {
        return box(input, OPENING_DEPTH - FLOOR_THICKNESS, OPENING_DEPTH, MIDDLE);
    }

    /** The last pixel of the spout, the light gray one. It shows where the output is. */
    public static double[] rim(int output) {
        return box(output, 0, RIM_DEPTH, SPOUT);
    }

    private static double[] middle(int input) {
        return box(input, OPENING_DEPTH, MIDDLE_DEPTH, MIDDLE);
    }

    /** The same straight ahead and sideways: in every direction the middle ends four pixels before the edge. */
    private static double[] spout(int output, double from) {
        return box(output, from, BLOCK - MIDDLE_DEPTH, SPOUT);
    }

    /** A box in front of this side, centered, from one depth to the other. */
    private static double[] box(int side, double from, double to, int width) {
        double start = start(width);
        double[] box = { start, start, start, 1 - start, 1 - start, 1 - start };
        int axis = AXIS[side];
        boolean farSide = (side & 1) == 1;
        box[axis] = (farSide ? BLOCK - to : from) / BLOCK;
        box[axis + 3] = (farSide ? BLOCK - from : to) / BLOCK;
        return box;
    }

    private static double start(int width) {
        return (BLOCK - width) / 2 / BLOCK;
    }
}
