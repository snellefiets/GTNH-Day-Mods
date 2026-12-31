package com.snellefiets.daycreatures.place;

import com.snellefiets.daycreatures.tree.BlockLook;

/** Finds out where a leap ends, over a fence or a ditch for example. */
public final class Landing {

    /** The highest point above the straight line from one end to the other, compared to its length. */
    public static final double ARC = 0.3;
    /** In blocks. */
    public static final int FURTHEST = 8;
    private static final int SHORTEST = 2;
    private static final int[] HEIGHTS = { 0, 1, -1, 2, -2 };
    private static final double STEP = 0.5;

    private final BlockLook look;
    private final double[] feet;
    private final int deepestStep;

    /**
     * @param feet        x, y and z of where it begins
     * @param deepestStep it does not land further down than this
     */
    public Landing(BlockLook look, double[] feet, int deepestStep) {
        this.deepestStep = deepestStep;
        this.look = look;
        this.feet = feet;
    }

    /**
     * Over the next thing that is in the way in this direction. If nothing is, as far as it gets.
     *
     * @param room to find out what is in the way
     * @return x, y and z, {@code null} if there is no such place
     */
    public double[] beyond(Room room, double angle, int furthest) {
        int free = room.free(feet, angle, furthest);
        double[] last = null;
        for (int distance = SHORTEST; distance <= furthest; distance++) {
            double[] there = at(feet[0] + Math.cos(angle) * distance, feet[2] + Math.sin(angle) * distance);
            if (there == null) continue;
            if (distance > free + 1) return there;
            last = there;
        }
        return free < furthest ? null : last;
    }

    /** @return the middle of this block with the height for its feet, {@code null} if it cannot leap there */
    public double[] at(double x, double z) {
        int blockX = (int) Math.floor(x);
        int blockZ = (int) Math.floor(z);
        int y = (int) Math.floor(feet[1] + Room.ROUNDED);
        if (Math.hypot(x - feet[0], z - feet[2]) > FURTHEST + 1) return null;
        for (int up : HEIGHTS) {
            if (-up > deepestStep) continue;
            double[] there = { blockX + 0.5, y + up, blockZ + 0.5 };
            if (Room.canStand(look, blockX, y + up, blockZ) && isClear(there)) return there;
        }
        return null;
    }

    /** Is nothing in the way in the air? */
    private boolean isClear(double[] there) {
        double length = Math.hypot(there[0] - feet[0], there[2] - feet[2]);
        for (double gone = STEP; gone < length; gone += STEP) {
            double done = gone / length;
            double x = feet[0] + (there[0] - feet[0]) * done;
            double z = feet[2] + (there[2] - feet[2]) * done;
            double y = feet[1] + (there[1] - feet[1]) * done + height(length, done);
            if (!isFree(x, y, z)) return false;
        }
        return true;
    }

    /** @param done from 0 to 1 */
    public static double height(double length, double done) {
        return ARC * length * 4 * done * (1 - done);
    }

    private boolean isFree(double x, double y, double z) {
        int blockX = (int) Math.floor(x);
        int blockY = (int) Math.floor(y + Room.ROUNDED);
        int blockZ = (int) Math.floor(z);
        return look.kind(blockX, blockY, blockZ)
            .passable()
            && look.kind(blockX, blockY + 1, blockZ)
                .passable();
    }
}
