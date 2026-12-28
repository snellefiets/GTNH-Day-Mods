package com.snellefiets.daywaterflows.sealing;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import com.snellefiets.daywaterflows.flow.Sides;

/**
 * The ways on from a block, in the order in which the search takes them: up, the four {@link Sides}, down. Every
 * position is one number, see {@link CoordinatePacker}.
 */
final class Ways {

    static final int UP = -1;
    static final int FIRST_SIDE = 0;
    static final int DOWN = Sides.COUNT;

    private Ways() {}

    static long go(long pos, int way) {
        return switch (way) {
            case UP -> up(pos);
            case DOWN -> down(pos);
            default -> beside(pos, way, 1);
        };
    }

    /** From where water reaches this spot: from the four sides and, last, from above. */
    static long comeFrom(long pos, int way) {
        return way == DOWN ? up(pos) : go(pos, way);
    }

    static long up(long pos) {
        return move(pos, 0, 1, 0);
    }

    static long down(long pos) {
        return move(pos, 0, -1, 0);
    }

    static long beside(long pos, int side, int distance) {
        return move(pos, distance * Sides.DX[side], 0, distance * Sides.DZ[side]);
    }

    static long move(long pos, int x, int y, int z) {
        return CoordinatePacker
            .pack(CoordinatePacker.unpackX(pos) + x, height(pos) + y, CoordinatePacker.unpackZ(pos) + z);
    }

    static int height(long pos) {
        return CoordinatePacker.unpackY(pos);
    }

    static int distance(long one, long other) {
        return Math.abs(CoordinatePacker.unpackX(one) - CoordinatePacker.unpackX(other))
            + Math.abs(height(one) - height(other))
            + Math.abs(CoordinatePacker.unpackZ(one) - CoordinatePacker.unpackZ(other));
    }
}
