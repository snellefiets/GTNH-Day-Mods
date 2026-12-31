package com.snellefiets.daycreatures.place;

import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** How far one gets on foot in a straight line, without a path. */
public final class Room {

    /** Is this block too high to get onto it with one step, such as a fence? */
    public interface Barrier {

        boolean isAt(int x, int y, int z);
    }

    private static final int DIRECTIONS = 16;
    /** The way straight away from the danger counts so much more than the one towards it. */
    private static final double AWAY_COUNTS = 0.6;
    /** Its feet may be a little below the edge of a block. */
    static final double ROUNDED = 0.1;

    private final BlockLook look;
    private final Barrier barrier;
    private final int deepestStep;

    /** @param deepestStep so many blocks down it goes at once */
    public Room(BlockLook look, Barrier barrier, int deepestStep) {
        this.look = look;
        this.barrier = barrier;
        this.deepestStep = deepestStep;
    }

    /**
     * The direction with the most room, rather away from the danger.
     *
     * @param feet x, y and z
     * @param away from the danger, as an angle
     */
    public double widest(double[] feet, double away, int furthest) {
        double best = away;
        double most = -1;
        for (int i = 0; i < DIRECTIONS; i++) {
            double angle = away + Math.PI * 2 * i / DIRECTIONS;
            double worth = free(feet, angle, furthest) * (1 + AWAY_COUNTS * Math.cos(angle - away));
            if (worth <= most) continue;
            most = worth;
            best = angle;
        }
        return best;
    }

    /**
     * The direction it wants to take, or the one with the most room if something ends the way there.
     *
     * @param feet x, y and z
     * @param wish as an angle
     * @param away from the danger, as an angle
     */
    public double around(double[] feet, double wish, double away, int blocks) {
        return free(feet, wish, blocks) >= blocks ? wish : widest(feet, away, blocks);
    }

    /** @return so many blocks one can walk in this direction */
    public int free(double[] feet, double angle, int furthest) {
        int y = (int) Math.floor(feet[1] + ROUNDED);
        for (int i = 1; i <= furthest; i++) {
            int x = (int) Math.floor(feet[0] + Math.cos(angle) * i);
            int z = (int) Math.floor(feet[2] + Math.sin(angle) * i);
            y = step(x, y, z);
            if (y < BlockLook.BOTTOM) return i - 1;
        }
        return furthest;
    }

    /** @return is there an edge in this direction, too high to go down there? What else ends the way does not count. */
    public boolean hasDrop(double[] feet, double angle, int furthest) {
        int y = (int) Math.floor(feet[1] + ROUNDED);
        for (int i = 1; i <= furthest; i++) {
            int x = (int) Math.floor(feet[0] + Math.cos(angle) * i);
            int z = (int) Math.floor(feet[2] + Math.sin(angle) * i);
            int next = step(x, y, z);
            if (next < BlockLook.BOTTOM) return isDrop(x, y, z);
            y = next;
        }
        return false;
    }

    private boolean isDrop(int x, int y, int z) {
        for (int down = 0; down <= deepestStep + 1; down++) {
            if (!look.kind(x, y - down, z)
                .passable()) {
                return false;
            }
        }
        return true;
    }

    /** @return the height for its feet there, {@link BlockLook#NOWHERE} if it does not get there */
    private int step(int x, int y, int z) {
        if (barrier.isAt(x, y, z)) return BlockLook.NOWHERE;
        if (canStand(look, x, y, z)) return y;
        if (canStand(look, x, y + 1, z)) return y + 1;
        for (int down = 1; down <= deepestStep; down++) if (canStand(look, x, y - down, z)) return y - down;
        return BlockLook.NOWHERE;
    }

    static boolean canStand(BlockLook look, int x, int y, int z) {
        Kind below = look.kind(x, y - 1, z);
        return look.kind(x, y, z)
            .passable()
            && look.kind(x, y + 1, z)
                .passable()
            && !below.passable()
            && !below.givesWay();
    }
}
