package com.snellefiets.daywaterflows.sealing;

import com.snellefiets.daywaterflows.flow.Sides;

/**
 * What happens on first contact with a piece of chunk. Old flowing disappears, and where a source that touches another
 * one would run out, a solid block goes, also behind blocks with gaps. Single sources stay open.
 * <p>
 * Every border between two chunks is sealed by the first of the two, but then in both directions. At that time nothing
 * has flowed on either side yet.
 */
public final class SealingRules {

    /**
     * A piece is as wide as the chunk, but flat. Otherwise it would take too long for one tick at deep water.
     */
    public static final int SIZE = 16;
    public static final int HEIGHT = 8;

    /** The piece and one block all around. */
    private static final int WIDTH = SIZE + 2;
    private static final int ONE_X = 1;
    private static final int ONE_Z = WIDTH;
    private static final int ONE_Y = WIDTH * WIDTH;

    private final int[] grid = new int[WIDTH * WIDTH * (HEIGHT + 2)];
    private final GapSealer gaps;
    private ISealingWorld world;
    private int fromX;
    private int fromY;
    private int fromZ;

    /** @param distance so many blocks with gaps in a row let something through, less than a chunk is wide */
    public SealingRules(int distance) {
        gaps = new GapSealer(distance);
    }

    /** Processes the piece with this corner. All 8 neighbor chunks have to be loaded and fully generated. */
    public void process(ISealingWorld world, int fromX, int fromY, int fromZ) {
        this.world = world;
        this.fromX = fromX;
        this.fromY = fromY;
        this.fromZ = fromZ;
        if (!read()) {
            return;
        }
        forAll(this::inside);
        // Only now all old flowing is gone here
        forAll(this::behindGaps);
        for (int y = 0; y < HEIGHT; y++) {
            for (int i = 0; i < SIZE; i++) {
                for (int side = 0; side < Sides.COUNT; side++) {
                    atBorder(borderX(side, i), y, borderZ(side, i), side);
                }
            }
        }
    }

    /** For something that happens at a block of the piece. */
    private interface Step {

        void at(int x, int y, int z);
    }

    private static void forAll(Step step) {
        for (int y = 0; y < HEIGHT; y++) {
            for (int z = 0; z < SIZE; z++) {
                for (int x = 0; x < SIZE; x++) {
                    step.at(x, y, z);
                }
            }
        }
    }

    private static int spot(int x, int y, int z) {
        return (y + 1) * ONE_Y + (z + 1) * ONE_Z + x + ONE_X;
    }

    /** Look at everything once. {@code false} if there is no liquid here at all, as almost everywhere. */
    private boolean read() {
        int n = 0;
        int wet = 0;
        for (int y = -1; y <= HEIGHT; y++) {
            for (int z = -1; z <= SIZE; z++) {
                for (int x = -1; x <= SIZE; x++) {
                    int here = world.read(fromX + x, fromY + y, fromZ + z);
                    grid[n++] = here;
                    wet |= here;
                }
            }
        }
        return wet != ISealingWorld.NONE;
    }

    /** A block in the own chunk. */
    private void inside(int x, int y, int z) {
        int spot = spot(x, y, z);
        int here = grid[spot];
        if (here == ISealingWorld.NONE || world.isReady(Math.abs(here), fromX + x, fromZ + z)) {
            return;
        }
        if (here < 0) {
            world.clear(fromX + x, fromY + y, fromZ + z);
            grid[spot] = ISealingWorld.NONE;
            return;
        }
        if (!world.needsSeal(here) || !touchesAnother(spot, here)) {
            world.staysOpen(fromX + x, fromY + y, fromZ + z);
            return;
        }
        check(here, x, y - 1, z);
        for (int side = 0; side < Sides.COUNT; side++) {
            check(here, x + Sides.DX[side], y, z + Sides.DZ[side]);
        }
    }

    /** Everything open right beside the source is closed by now. */
    private void behindGaps(int x, int y, int z) {
        int spot = spot(x, y, z);
        int source = grid[spot];
        if (source <= 0 || world.isReady(source, fromX + x, fromZ + z)
            || !world.needsSeal(source)
            || !touchesAnother(spot, source)) {
            return;
        }
        for (int way = 0; way <= Sides.DOWN; way++) {
            if (grid[spot(x + Sides.DX[way], y + Sides.DY[way], z + Sides.DZ[way])] == ISealingWorld.NONE) {
                gaps.close(world, fromX + x, fromY + y, fromZ + z, way);
            }
        }
    }

    private boolean touchesAnother(int spot, int source) {
        return grid[spot + ONE_X] == source || grid[spot - ONE_X] == source
            || grid[spot + ONE_Z] == source
            || grid[spot - ONE_Z] == source
            || grid[spot + ONE_Y] == source
            || grid[spot - ONE_Y] == source;
    }

    /**
     * If the source would run out to here, it becomes solid. In the neighbor chunk only if that one is not ready yet.
     */
    private void check(int source, int x, int y, int z) {
        int spot = spot(x, y, z);
        int here = grid[spot];
        // Old flowing still disappears, also that of another liquid. Then there would be a hole here
        boolean open = here < 0 ? !world.isReady(-here, fromX + x, fromZ + z)
            : here == ISealingWorld.NONE && world.isFree(fromX + x, fromY + y, fromZ + z);
        if (open && !world.isReady(source, fromX + x, fromZ + z)) {
            world.seal(fromX + x, fromY + y, fromZ + z);
            grid[spot] = ISealingWorld.NONE;
        }
    }

    /** A block in the own chunk, right at the border. Opposite there can be a source that would run out to here. */
    private void atBorder(int x, int y, int z, int side) {
        int dx = Sides.DX[side];
        int dz = Sides.DZ[side];
        int source = grid[spot(x + dx, y, z + dz)];
        if (source <= 0 || !world.needsSeal(source) || world.isReady(source, fromX + x + dx, fromZ + z + dz)) {
            return;
        }
        // Behind it the grid ends
        boolean another = touchesAnotherBeyond(x + dx, y, z + dz, dx, dz, source)
            || world.read(fromX + x + 2 * dx, fromY + y, fromZ + z + 2 * dz) == source;
        if (another) {
            check(source, x, y, z);
        }
    }

    private boolean touchesAnotherBeyond(int x, int y, int z, int dx, int dz, int source) {
        int spot = spot(x, y, z);
        int across = dx == 0 ? ONE_X : ONE_Z;
        return grid[spot + ONE_Y] == source || grid[spot - ONE_Y] == source
            || grid[spot + across] == source
            || grid[spot - across] == source
            || grid[spot(x - dx, y, z - dz)] == source;
    }

    /** The i-th block on this side of the chunk. */
    private static int borderX(int side, int i) {
        return atBorder(Sides.DX[side], i);
    }

    private static int borderZ(int side, int i) {
        return atBorder(Sides.DZ[side], i);
    }

    private static int atBorder(int direction, int i) {
        if (direction == 0) {
            return i;
        }
        return direction < 0 ? 0 : SIZE - 1;
    }
}
