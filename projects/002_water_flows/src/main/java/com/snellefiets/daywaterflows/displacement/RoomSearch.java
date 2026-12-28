package com.snellefiets.daywaterflows.displacement;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import com.snellefiets.daywaterflows.flow.IRuleWorld;

/**
 * Looks for room for liquid that had to give way somewhere: at the place itself, then in the layer below it, beside it
 * and in the layer above. Only if all of that is full it goes further away, again down and to the sides first, and in
 * the end from the surface. Nothing jumps through a solid corner. Does not know Minecraft, only {@link IRuleWorld}.
 * <p>
 * If a device has placed a full block at the place, the old contents must not rise. Otherwise every basin that a
 * machine refills itself would overflow.
 */
public final class RoomSearch {

    /** First down, then to the sides, up last. */
    private static final int[] DX = { 0, 0, 0, -1, 1, 0 };
    private static final int[] DY = { -1, 0, 0, 0, 0, 1 };
    private static final int[] DZ = { 0, -1, 1, 0, 0, 0 };
    private static final int ALL_SIDES = 6;
    private static final int WITHOUT_UP = 5;

    private static final boolean MAY_RISE = true;

    private final int searchLimit;

    /** @param searchLimit it looks at this many blocks at most further away, and once more from the surface */
    public RoomSearch(int searchLimit) {
        this.searchLimit = searchLimit;
    }

    static long beside(long pos, int side) {
        return CoordinatePacker.pack(
            CoordinatePacker.unpackX(pos) + DX[side],
            CoordinatePacker.unpackY(pos) + DY[side],
            CoordinatePacker.unpackZ(pos) + DZ[side]);
    }

    static boolean hasRoomIn(int level) {
        return level != IRuleWorld.WALL && level < IRuleWorld.FULL;
    }

    /**
     * Is there room at the place, right beside it or at the very top of the liquid above it? Only then it is worth
     * searching again after a longer time.
     */
    static boolean hasRoom(IRuleWorld world, int x, int y, int z, boolean mayRise) {
        if (hasRoomIn(world.level(x, y, z)) || hasRoomBeside(world, x, y, z, mayRise ? ALL_SIDES : WITHOUT_UP)) {
            return true;
        }
        int top = y;
        while (mayRise && world.level(x, top + 1, z) == IRuleWorld.FULL) {
            top++;
        }
        return top > y && hasRoomBeside(world, x, top, z, ALL_SIDES);
    }

    private static boolean hasRoomBeside(IRuleWorld world, int x, int y, int z, int sides) {
        for (int side = 0; side < sides; side++) {
            if (hasRoomIn(world.level(x + DX[side], y + DY[side], z + DZ[side]))) {
                return true;
            }
        }
        return false;
    }

    /** Would everything find room? Nothing changes in the world. */
    public boolean fits(IRuleWorld world, int x, int y, int z, int steps) {
        // Every place has its turn only once, so everything may stay as it is in between
        RoomWalk.IPlacement pretend = (hereX, hereY, hereZ, leftover) -> {
            int level = world.level(hereX, hereY, hereZ);
            return level == IRuleWorld.WALL ? leftover : Math.max(0, leftover - (IRuleWorld.FULL - level));
        };
        return leftover(new RoomWalk(world, pretend, x, y, z, steps), y, MAY_RISE) == 0;
    }

    /** @return steps for which there is no room anywhere */
    public int spread(IRuleWorld world, int x, int y, int z, int steps, boolean mayRise) {
        return leftover(new RoomWalk(world, world::insert, x, y, z, steps), y, mayRise);
    }

    private int leftover(RoomWalk walk, int y, boolean mayRise) {
        walk.fillStart();
        walk.fillAround(y, mayRise ? 1 : 0);
        walk.goFurther(y, WITHOUT_UP, searchLimit);
        if (mayRise) {
            int surface = walk.surface();
            walk.fillAround(surface, 1);
            walk.goFurther(surface, ALL_SIDES, searchLimit);
        }
        return walk.leftover();
    }
}
