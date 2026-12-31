package com.snellefiets.daycreatures.tree;

/** Can a small animal run straight from one point to another without cutting the edge of a block? */
public final class StraightWay {

    private static final double STEP = 0.1;
    /** So far to both sides it needs room, in blocks. */
    private static final double MARGIN = 0.1;

    private StraightWay() {}

    /**
     * @param from x and z, the block it stands in does not count
     * @param to   x and z
     */
    public static boolean isFree(BlockLook look, int y, double[] from, double[] to) {
        double length = Math.hypot(to[0] - from[0], to[1] - from[1]);
        double aheadX = (to[0] - from[0]) / length;
        double aheadZ = (to[1] - from[1]) / length;
        for (double way = STEP; way < length; way += STEP) {
            for (int side = -1; side <= 1; side++) {
                double x = from[0] + aheadX * way - aheadZ * MARGIN * side;
                double z = from[1] + aheadZ * way + aheadX * MARGIN * side;
                if (isBlocked(look, (int) Math.floor(x), y, (int) Math.floor(z), from)) return false;
            }
        }
        return true;
    }

    private static boolean isBlocked(BlockLook look, int x, int y, int z, double[] from) {
        boolean standsThere = x == (int) Math.floor(from[0]) && z == (int) Math.floor(from[1]);
        return !standsThere && !look.kind(x, y, z)
            .passable();
    }
}
