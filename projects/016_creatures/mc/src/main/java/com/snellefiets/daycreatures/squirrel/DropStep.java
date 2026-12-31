package com.snellefiets.daycreatures.squirrel;

import java.util.List;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;
import com.snellefiets.daycreatures.tree.Columns;

/** Down through the leaves, or out of a bush, if there is no trunk to climb. Used after a tree was felled. */
final class DropStep extends RailStep {

    private static final int REACH = 4;
    private static final List<int[]> AROUND = Columns.around(REACH);
    private static final int DEEPEST = 40;

    private final int x;
    private final int y;
    private final int z;

    private DropStep(SquirrelMind mind, int x, int y, int z) {
        super(mind);
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /** The nearest column that leads to free ground, {@code null} if there is none. */
    static DropStep find(SquirrelMind mind) {
        BlockLook look = mind.wildlife().look;
        int x = (int) Math.floor(mind.animal.getX());
        int y = (int) Math.floor(mind.animal.getY() + 0.1);
        int z = (int) Math.floor(mind.animal.getZ());
        for (int[] column : AROUND) {
            if (!isFree(look, x, y, z, column)) continue;
            int bottom = y;
            while (y - bottom < DEEPEST && look.kind(x + column[0], bottom - 1, z + column[1])
                .passable()) {
                bottom--;
            }
            Kind ground = look.kind(x + column[0], bottom - 1, z + column[1]);
            boolean carries = ground == Kind.SOIL || ground == Kind.SOLID;
            boolean isFree = look.kind(x + column[0], bottom, z + column[1]) == Kind.FREE;
            if (carries && isFree) return new DropStep(mind, x + column[0], bottom, z + column[1]);
        }
        return null;
    }

    /** Does it get straight to this column? */
    private static boolean isFree(BlockLook look, int x, int y, int z, int[] column) {
        int ring = Columns.ring(column);
        for (int i = 1; i <= ring; i++) {
            int besideX = (int) Math.round((double) column[0] * i / ring);
            int besideZ = (int) Math.round((double) column[1] * i / ring);
            boolean isFree = look.kind(x + besideX, y, z + besideZ)
                .passable();
            if (!isFree) return false;
        }
        return true;
    }

    @Override
    boolean plan() {
        leaf(x + 0.5, animal.getY(), z + 0.5);
        leaf(x + 0.5, y, z + 0.5);
        return true;
    }

    @Override
    Result arrive() {
        mind.letGo();
        return Result.DONE;
    }

    @Override
    boolean canStop() {
        return false;
    }
}
