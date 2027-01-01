package com.snellefiets.dayblocklabels.label;

/**
 * A side of a block and its own coordinate system: u to the right, v up, n out of the block, all in pixels and as
 * seen by someone standing in front of it. Works without Minecraft classes.
 */
public final class BlockFace {

    /** Minecraft counts the sides of a block from 0 to 5. */
    public static final int SIDES = 6;

    /** Where you look with facing 0 to 3: south, west, north, east. x and z of each. */
    private static final int[][] FACINGS = { { 0, 1 }, { -1, 0 }, { 0, -1 }, { 1, 0 } };
    /** Out of the block, in Minecraft's order: down, up, north, south, west, east. */
    private static final int[][] OUTWARD = { { 0, -1, 0 }, { 0, 1, 0 }, { 0, 0, -1 }, { 0, 0, 1 }, { -1, 0, 0 },
        { 1, 0, 0 } };

    public final int[] right;
    public final int[] up;
    public final int[] out;
    public final double width;
    public final double height;
    /** The bottom left corner, in blocks, relative to the block. */
    public final double[] corner = new double[3];

    /**
     * @param bounds smallest x, y, z and largest x, y, z of the block, 0 to 1
     * @param side   0 to 5 as in Minecraft
     * @param facing 0 to 3, only counts on the top and bottom of the block
     */
    public BlockFace(double[] bounds, int side, int facing) {
        out = OUTWARD[side];
        if (side < 2) {
            int[] ahead = FACINGS[facing & 3];
            // On the ceiling the top of the picture is what lies behind you
            int s = side == 1 ? 1 : -1;
            up = new int[] { s * ahead[0], 0, s * ahead[1] };
            right = new int[] { -ahead[1], 0, ahead[0] };
        } else {
            up = new int[] { 0, 1, 0 };
            right = new int[] { out[2], 0, -out[0] };
        }
        double w = 0;
        double h = 0;
        for (int i = 0; i < 3; i++) {
            double from = bounds[i];
            double to = bounds[i + 3];
            int sum = right[i] + up[i] + out[i];
            // Every axis belongs to exactly one of the three directions
            boolean normal = out[i] != 0;
            corner[i] = normal == sum > 0 ? to : from;
            w += Math.abs(right[i]) * (to - from) * 16;
            h += Math.abs(up[i]) * (to - from) * 16;
        }
        width = w;
        height = h;
    }

    /** @return position in blocks, relative to the block */
    public double[] point(double u, double v, double n) {
        double[] p = new double[3];
        for (int i = 0; i < 3; i++) p[i] = corner[i] + (u * right[i] + v * up[i] + n * out[i]) / 16;
        return p;
    }

    public double u(double x, double y, double z) {
        return along(right, x, y, z);
    }

    public double v(double x, double y, double z) {
        return along(up, x, y, z);
    }

    /** @return how far the point is in front of the face, negative behind it */
    public double n(double x, double y, double z) {
        return along(out, x, y, z);
    }

    private double along(int[] axis, double x, double y, double z) {
        return 16 * ((x - corner[0]) * axis[0] + (y - corner[1]) * axis[1] + (z - corner[2]) * axis[2]);
    }

    /** @return smallest x, y, z and largest x, y, z of a box that lies on the face */
    public double[] box(LabelLayout.Rectangle r, double depth) {
        double[] a = point(r.x, r.y, 0);
        double[] b = point(r.right(), r.top(), depth);
        double[] box = new double[6];
        for (int i = 0; i < 3; i++) {
            box[i] = Math.min(a[i], b[i]);
            box[i + 3] = Math.max(a[i], b[i]);
        }
        return box;
    }
}
