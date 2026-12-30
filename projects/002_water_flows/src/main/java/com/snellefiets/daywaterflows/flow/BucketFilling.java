package com.snellefiets.daywaterflows.flow;

import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;

/**
 * An empty bucket only takes a full block. If there is enough around it, the clicked block gets what it is missing from
 * there. If that is not enough, it goes on outwards through connected liquid on request. A mop bucket gathers the same
 * way. Does not know Minecraft, only {@link IRuleWorld}.
 */
public final class BucketFilling {

    /** The 8 neighbors at the same height and the block below. */
    private static final int[] DX = { -1, 0, 1, -1, 1, -1, 0, 1, 0 };
    private static final int[] DY = { 0, 0, 0, 0, 0, 0, 0, 0, -1 };
    private static final int[] DZ = { -1, -1, -1, 0, 0, 1, 1, 1, 0 };
    private static final ForgeDirection[] SIDES = ForgeDirection.VALID_DIRECTIONS;

    private final IRuleWorld world;
    private final int x;
    private final int y;
    private final int z;
    /** Where something can come from, sorted by distance. The direct neighbors are always first. */
    private final LongArrayList sources = new LongArrayList();
    /** This much was in each of them. */
    private final IntArrayList before = new IntArrayList();
    /** Where the steps came from, one after the other. */
    private final LongArrayList origins = new LongArrayList();

    private BucketFilling(IRuleWorld world, int x, int y, int z) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        for (int i = 0; i < DX.length; i++) {
            long neighbor = CoordinatePacker.pack(x + DX[i], y + DY[i], z + DZ[i]);
            sources.add(neighbor);
            before.add(level(neighbor));
        }
    }

    /**
     * Afterwards the block is full.
     *
     * @param range it may go on this many steps outside the direct neighbors, 0 means not at all
     * @return {@code null} if there is too little here or around it. Then nothing has moved
     */
    public static BucketFilling begin(IRuleWorld world, int x, int y, int z, int range) {
        BucketFilling filling = new BucketFilling(world, x, y, z);
        if (filling.search(range, IRuleWorld.FULL) < IRuleWorld.FULL) {
            return null;
        }
        filling.fillUpTo(IRuleWorld.FULL);
        if (world.level(x, y, z) < IRuleWorld.FULL) {
            // Someone allows no changes here
            filling.putBack();
            return null;
        }
        return filling;
    }

    /**
     * For whoever is content with less. Afterwards the block holds what was wanted, or everything there is within
     * reach.
     *
     * @param range as in {@link #begin}
     */
    public static BucketFilling gather(IRuleWorld world, int x, int y, int z, int range, int wanted) {
        BucketFilling filling = new BucketFilling(world, x, y, z);
        if (filling.search(range, wanted) > 0) {
            filling.fillUpTo(wanted);
        }
        return filling;
    }

    /** @return steps within reach, no further than it takes for the wanted ones. 0 if there is nothing right here */
    private int search(int range, int wanted) {
        int sum = world.level(x, y, z);
        if (sum <= 0) {
            return 0;
        }
        for (int i = 0; i < DX.length; i++) {
            sum += Math.max(0, before.getInt(i));
        }
        return sum < wanted ? sum + searchOn(range, wanted - sum) : sum;
    }

    /** Stops early if nothing is left, or if someone allows no changes. */
    private void fillUpTo(int wanted) {
        int missing = wanted - world.level(x, y, z);
        while (missing > 0 && takeOne()) {
            missing--;
        }
    }

    /**
     * From block to block, as long as there is something in it. Stops as soon as it is enough, so there are always only
     * a few.
     *
     * @return steps that are added out there
     */
    private int searchOn(int range, int missing) {
        // First the clicked block, then everything connected from there
        LongArrayList path = new LongArrayList();
        path.add(CoordinatePacker.pack(x, y, z));
        int found = 0;
        int start = 0;
        for (int step = 1; step <= range; step++) {
            int end = path.size();
            for (int n = start; n < end && found < missing; n++) {
                found += searchBeside(path, path.getLong(n), missing - found);
            }
            start = end;
        }
        return found;
    }

    /** @return steps that are added here */
    private int searchBeside(LongArrayList path, long from, int missing) {
        int found = 0;
        for (int i = 0; i < SIDES.length && found < missing; i++) {
            long there = go(from, SIDES[i]);
            int level = level(there);
            if (level > 0 && !path.contains(there)) {
                path.add(there);
                found += addSource(there, level);
            }
        }
        return found;
    }

    private static long go(long from, ForgeDirection side) {
        return CoordinatePacker.pack(
            CoordinatePacker.unpackX(from) + side.offsetX,
            CoordinatePacker.unpackY(from) + side.offsetY,
            CoordinatePacker.unpackZ(from) + side.offsetZ);
    }

    /** @return steps that are added with it, none if it is a direct neighbor and counts already */
    private int addSource(long there, int level) {
        if (sources.contains(there)) {
            return 0;
        }
        sources.add(there);
        before.add(level);
        return level;
    }

    private int level(long there) {
        return world
            .level(CoordinatePacker.unpackX(there), CoordinatePacker.unpackY(there), CoordinatePacker.unpackZ(there));
    }

    /**
     * From the direct neighbor that holds the most right now. If they are empty, one after the other from further out.
     */
    private boolean takeOne() {
        int choice = fullestNeighbor();
        if (level(sources.getLong(choice)) <= 0) {
            choice = nextFurtherOut();
        }
        if (choice == sources.size() || takeFrom(sources.getLong(choice)) == 0) {
            return false;
        }
        origins.add(sources.getLong(choice));
        return true;
    }

    private int fullestNeighbor() {
        int fullest = 0;
        for (int i = 1; i < DX.length; i++) {
            if (level(sources.getLong(i)) > level(sources.getLong(fullest))) {
                fullest = i;
            }
        }
        return fullest;
    }

    /** One behind the last if all of them are empty. */
    private int nextFurtherOut() {
        int next = DX.length;
        while (next < sources.size() && level(sources.getLong(next)) <= 0) {
            next++;
        }
        return next;
    }

    private int takeFrom(long there) {
        return world.move(
            CoordinatePacker.unpackX(there),
            CoordinatePacker.unpackY(there),
            CoordinatePacker.unpackZ(there),
            x,
            y,
            z,
            1);
    }

    private void giveBackTo(long there) {
        world.move(
            x,
            y,
            z,
            CoordinatePacker.unpackX(there),
            CoordinatePacker.unpackY(there),
            CoordinatePacker.unpackZ(there),
            1);
    }

    /** Nobody took the full block. Every step goes back to where it came from. */
    public void putBack() {
        while (!origins.isEmpty()) {
            giveBackTo(origins.popLong());
        }
    }

    /** Wherever there is less now, it goes on. */
    public void wake(FlowRules rules) {
        rules.levelDropped(world, x, y, z, IRuleWorld.FULL);
        for (int i = 0; i < sources.size(); i++) {
            long there = sources.getLong(i);
            if (level(there) < before.getInt(i)) {
                rules.levelDropped(
                    world,
                    CoordinatePacker.unpackX(there),
                    CoordinatePacker.unpackY(there),
                    CoordinatePacker.unpackZ(there),
                    before.getInt(i));
            }
        }
    }
}
