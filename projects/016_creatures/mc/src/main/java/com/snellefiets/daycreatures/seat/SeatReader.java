package com.snellefiets.daycreatures.seat;

import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** Finds out whether a bird can land in a column. Only the highest block counts, so it is always in the open. */
public final class SeatReader {

    private static final int[][] SIDES = { { 1, 0 }, { 0, 1 }, { -1, 0 }, { 0, -1 } };
    /** A single block or fence on the ground is a seat, a single step in a meadow is not. */
    private static final int BUILT_DROP = 1;
    private static final int NATURAL_DROP = 2;
    private static final double SAME_HEIGHT = 0.05;

    private SeatReader() {}

    /** The edge of a roof, a fence, a chimney, a treetop. {@code null} if there is nothing like that. */
    public static Seat edge(SeatLook look, int x, int z) {
        int top = look.top(x, z);
        boolean built = top > BlockLook.BOTTOM && look.isBuilt(x, top, z);
        int drop = drop(look, x, top, z);
        if (top <= BlockLook.BOTTOM || drop < (built ? BUILT_DROP : NATURAL_DROP)) return null;
        double[] feet = feet(look, x, top, z);
        Seat.Kind kind = built ? Seat.Kind.BUILT : Seat.Kind.NATURAL;
        return feet == null ? null : new Seat(feet, kind, drop);
    }

    /** A dry spot on natural ground, with room to hop about. */
    public static Seat ground(SeatLook look, int x, int z) {
        int top = look.top(x, z);
        if (!isMeadow(look, x, top, z)) return null;
        for (int[] side : SIDES) if (look.top(x + side[0], z + side[1]) != top) return null;
        double[] feet = feet(look, x, top, z);
        return feet == null ? null : new Seat(feet, Seat.Kind.GROUND, 0);
    }

    private static boolean isMeadow(SeatLook look, int x, int top, int z) {
        return top > BlockLook.BOTTOM && look.kind(x, top, z) == Kind.SOIL;
    }

    /** May a bird that stands there go on to this point, x and z? Only on dry natural ground of the same height. */
    public static boolean isLevel(SeatLook look, Seat from, double[] to, double halfWidth) {
        int level = look.top(from.columnX(), from.columnZ());
        for (int x = (int) Math.floor(to[0] - halfWidth); x <= (int) Math.floor(to[0] + halfWidth); x++) {
            for (int z = (int) Math.floor(to[1] - halfWidth); z <= (int) Math.floor(to[1] + halfWidth); z++) {
                if (look.top(x, z) != level || !isMeadow(look, x, level, z)) return false;
                double[] feet = feet(look, x, level, z);
                if (feet == null || Math.abs(feet[1] - from.y) > SAME_HEIGHT) return false;
            }
        }
        return true;
    }

    /** One block below the highest leaves. */
    public static Seat crown(SeatLook look, int x, int z) {
        int top = look.top(x, z);
        if (top <= BlockLook.BOTTOM + 1) return null;
        if (look.kind(x, top, z) != Kind.LEAVES || look.kind(x, top - 1, z) != Kind.LEAVES) return null;
        return new Seat(new double[] { x + 0.5, top - 1, z + 0.5 }, Seat.Kind.CROWN, 0);
    }

    /** Whatever is on top there, no matter how it looks. For a bird that only wants to get away. */
    public static Seat anything(SeatLook look, int x, int z) {
        int top = look.top(x, z);
        double[] feet = top <= BlockLook.BOTTOM ? null : feet(look, x, top, z);
        if (feet == null) return null;
        if (look.kind(x, top, z) == Kind.SOIL) return new Seat(feet, Seat.Kind.GROUND, 0);
        return new Seat(feet, look.isBuilt(x, top, z) ? Seat.Kind.BUILT : Seat.Kind.NATURAL, 0);
    }

    /** Is it still there, as it was? */
    public static boolean holds(SeatLook look, Seat seat) {
        int x = seat.columnX();
        int z = seat.columnZ();
        if (seat.kind == Seat.Kind.CROWN) return look.kind(x, (int) Math.floor(seat.y), z) == Kind.LEAVES;
        int top = look.top(x, z);
        double[] feet = top <= BlockLook.BOTTOM ? null : feet(look, x, top, z);
        return feet != null && Math.abs(feet[1] - seat.y) < SAME_HEIGHT;
    }

    private static double[] feet(SeatLook look, int x, int top, int z) {
        Kind kind = look.kind(x, top, z);
        if (kind.givesWay() || !look.isClear(x, top + 1, z)) return null;
        return look.hurts(x, top, z) ? null : look.surface(x, top, z);
    }

    private static int drop(SeatLook look, int x, int top, int z) {
        int deepest = 0;
        for (int[] side : SIDES) {
            int beside = look.top(x + side[0], z + side[1]);
            if (beside >= BlockLook.BOTTOM) deepest = Math.max(deepest, top - beside);
        }
        return deepest;
    }
}
