package com.snellefiets.daywaterflows.flow;

/** The flow rules. They do not know Minecraft, only {@link IRuleWorld}. */
public final class FlowRules {

    private final int minDifference;
    private final int edgeSearch;
    private final int dipSearch;

    public FlowRules(int minDifference, int edgeSearch, int dipSearch) {
        this.minDifference = minDifference;
        this.edgeSearch = edgeSearch;
        this.dipSearch = dipSearch;
    }

    /**
     * Calculates this block once. The level is read again after every move, because the neighbors already hear about it
     * and can change something themselves.
     */
    public void calculate(IRuleWorld world, int x, int y, int z) {
        boolean moved = flowDown(world, x, y, z);
        moved |= flowSideways(world, x, y, z);
        if (moved) {
            return;
        }
        if (world.level(x, y, z) == 1) {
            flowLastStep(world, x, y, z);
        } else if (looksForDip(world, x, y, z)) {
            flowToDip(world, x, y, z);
        }
    }

    /**
     * Would something flow down, sideways or to an edge here if the block had its turn now? Moves nothing. For a dip
     * farther away ask {@link #findsDip}.
     */
    public boolean canFlow(IRuleWorld world, int x, int y, int z) {
        int here = world.level(x, y, z);
        if (here <= 0) {
            return false;
        }
        if (hasRoom(world.level(x, y - 1, z))) {
            return true;
        }
        for (int side = 0; side < Sides.COUNT; side++) {
            int there = world.level(x + Sides.DX[side], y, z + Sides.DZ[side]);
            if (there != IRuleWorld.WALL && here - there >= minDifference
                || here == 1 && distanceToEdge(world, x, y, z, side) > 0) {
                return true;
            }
        }
        return false;
    }

    /** Is it worth giving this block a turn, even if nothing around it has changed? */
    public boolean isStuck(IRuleWorld world, int x, int y, int z) {
        return canFlow(world, x, y, z) || findsDip(world, x, y, z);
    }

    /** Would this block find a dip? Moves nothing. */
    public boolean findsDip(IRuleWorld world, int x, int y, int z) {
        if (!looksForDip(world, x, y, z)) {
            return false;
        }
        for (int side = 0; side < Sides.COUNT; side++) {
            if (distanceToDip(world, x, y, z, side, dipSearch) > 0) {
                return true;
            }
        }
        return false;
    }

    private boolean flowDown(IRuleWorld world, int x, int y, int z) {
        int here = world.level(x, y, z);
        return here > 0 && hasRoom(world.level(x, y - 1, z)) && move(world, x, y, z, x, y - 1, z, here);
    }

    /** To the lowest neighbor, on a tie chance decides. */
    private boolean flowSideways(IRuleWorld world, int x, int y, int z) {
        int here = world.level(x, y, z);
        if (here < minDifference) {
            return false;
        }
        int lowest = IRuleWorld.FULL;
        int choice = -1;
        int ties = 0;
        for (int side = 0; side < Sides.COUNT; side++) {
            int there = world.level(x + Sides.DX[side], y, z + Sides.DZ[side]);
            if (there == IRuleWorld.WALL || there > lowest) {
                continue;
            }
            ties = there < lowest ? 1 : ties + 1;
            lowest = there;
            if (ties == 1 || world.random(ties) == 0) {
                choice = side;
            }
        }
        int difference = here - lowest;
        return choice >= 0 && difference >= minDifference
            && move(world, x, y, z, x + Sides.DX[choice], y, z + Sides.DZ[choice], difference / 2);
    }

    /** 1/8 stays lying, unless there is an edge near enough in a straight line. Then it moves one block towards it. */
    private void flowLastStep(IRuleWorld world, int x, int y, int z) {
        int nearest = edgeSearch + 1;
        int choice = -1;
        int ties = 0;
        for (int side = 0; side < Sides.COUNT; side++) {
            int distance = distanceToEdge(world, x, y, z, side);
            if (distance == 0 || distance > nearest) {
                continue;
            }
            ties = distance < nearest ? 1 : ties + 1;
            nearest = distance;
            if (ties == 1 || world.random(ties) == 0) {
                choice = side;
            }
        }
        if (choice >= 0) {
            move(world, x, y, z, x + Sides.DX[choice], y, z + Sides.DZ[choice], 1);
        }
    }

    /** @return distance to the edge, 0 if there is none */
    private int distanceToEdge(IRuleWorld world, int x, int y, int z, int side) {
        for (int distance = 1; distance <= edgeSearch; distance++) {
            int thereX = x + Sides.DX[side] * distance;
            int thereZ = z + Sides.DZ[side] * distance;
            if (world.level(thereX, y, thereZ) != 0) {
                return 0;
            }
            if (hasRoom(world.level(thereX, y - 1, thereZ))) {
                return distance;
            }
        }
        return 0;
    }

    /** Only at the surface. If something stands above, that flows. */
    private boolean looksForDip(IRuleWorld world, int x, int y, int z) {
        return dipSearch > 0 && world.level(x, y, z) >= minDifference && world.level(x, y + 1, z) <= 0;
    }

    /** It is stuck on a flat slope. The nearest dip gets one step, on a tie chance decides. */
    private void flowToDip(IRuleWorld world, int x, int y, int z) {
        int range = dipSearch;
        int choice = -1;
        int ties = 0;
        for (int side = 0; side < Sides.COUNT; side++) {
            // Nobody needs to search farther than the nearest one so far
            int distance = distanceToDip(world, x, y, z, side, range);
            if (distance == 0) {
                continue;
            }
            ties = distance < range ? 1 : ties + 1;
            range = distance;
            if (ties == 1 || world.random(ties) == 0) {
                choice = side;
            }
        }
        if (choice >= 0) {
            move(world, x, y, z, x + Sides.DX[choice] * range, y, z + Sides.DZ[choice] * range, 1);
        }
    }

    /**
     * Goes straight along the surface. The dip can also be an empty block.
     *
     * @return distance to the dip, 0 if there is none
     */
    private int distanceToDip(IRuleWorld world, int x, int y, int z, int side, int range) {
        int here = world.level(x, y, z);
        for (int distance = 1; distance <= range; distance++) {
            int thereX = x + Sides.DX[side] * distance;
            int thereZ = z + Sides.DZ[side] * distance;
            int there = world.level(thereX, y, thereZ);
            if (there == IRuleWorld.WALL || there > here || there > 0 && world.level(thereX, y + 1, thereZ) > 0) {
                return 0;
            }
            if (here - there >= minDifference) {
                return distance;
            }
        }
        return 0;
    }

    /**
     * The only place where an amount gets from one block into another. Afterwards whoever has to notice it is awake at
     * both.
     *
     * @return {@code false} if nothing moved
     */
    public boolean move(IRuleWorld world, int x, int y, int z, int toX, int toY, int toZ, int steps) {
        int before = world.level(x, y, z);
        if (world.move(x, y, z, toX, toY, toZ, steps) <= 0) {
            return false;
        }
        levelDropped(world, x, y, z, before);
        wakeAround(world, toX, toY, toZ);
        return true;
    }

    /** There is less here than before. Whoever has to notice it wakes up. */
    public void levelDropped(IRuleWorld world, int x, int y, int z, int before) {
        wakeAround(world, x, y, z);
        if (world.level(x, y, z) == 0) {
            wakeLastSteps(world, x, y, z);
        }
        if (before == IRuleWorld.FULL && world.level(x, y + 1, z) == 0) {
            // Everything ran across a full block, now there is an edge here
            wakeLastSteps(world, x, y + 1, z);
        }
    }

    /** There was a wall here, now there is room. Whoever removed it already wakes the six neighbors. */
    void wallGone(IRuleWorld world, int x, int y, int z) {
        for (int height = y; height <= y + 1; height++) {
            if (world.level(x, height, z) == 0) {
                wakeLastSteps(world, x, height, z);
            }
        }
    }

    /** This block and its six neighbors. */
    static void wakeAround(IRuleWorld world, int x, int y, int z) {
        world.wake(x, y, z);
        world.wake(x, y - 1, z);
        world.wake(x, y + 1, z);
        for (int side = 0; side < Sides.COUNT; side++) {
            world.wake(x + Sides.DX[side], y, z + Sides.DZ[side]);
        }
    }

    /**
     * The last step looks for its edge several blocks far. If the way there becomes free, it only hears of it from
     * here: it is not a direct neighbor.
     */
    private void wakeLastSteps(IRuleWorld world, int x, int y, int z) {
        for (int side = 0; side < Sides.COUNT; side++) {
            wakeLastStep(world, x, y, z, side);
        }
    }

    /** Only the first one on this side. Behind it nobody looks this way. */
    private void wakeLastStep(IRuleWorld world, int x, int y, int z, int side) {
        for (int distance = 1; distance <= edgeSearch; distance++) {
            int thereX = x + Sides.DX[side] * distance;
            int thereZ = z + Sides.DZ[side] * distance;
            int there = world.level(thereX, y, thereZ);
            if (there == 1) {
                world.wake(thereX, y, thereZ);
            }
            if (there != 0) {
                return;
            }
        }
    }

    private static boolean hasRoom(int level) {
        return level != IRuleWorld.WALL && level < IRuleWorld.FULL;
    }
}
