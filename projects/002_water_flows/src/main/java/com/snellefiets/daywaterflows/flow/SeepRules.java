package com.snellefiets.daywaterflows.flow;

import java.util.function.IntSupplier;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;

/**
 * Water seeps slowly through blocks with gaps, like pipes and fences. One step disappears in front of them and appears
 * behind them in the same moment. Does not know Minecraft, only {@link IRuleWorld}.
 */
public final class SeepRules {

    private final FlowRules flowRules;
    private final int minDifference;
    private final SeepSearch search;
    private final IntSupplier ticksPerStep;
    private final SeepClock clock = new SeepClock();
    private final Target target = new Target();

    /** @param ticksPerStep so long every block with gaps rests after a step, no matter how much water touches it */
    public SeepRules(FlowRules flowRules, int minDifference, int distance, IntSupplier ticksPerStep) {
        this.flowRules = flowRules;
        this.minDifference = minDifference;
        search = new SeepSearch(distance);
        this.ticksPerStep = ticksPerStep;
    }

    /** Once per tick, before anything is calculated. */
    void tick() {
        clock.tick();
    }

    /** An active block has its turn. As long as something can still seep, it stays awake. */
    public void seep(IRuleWorld world, int x, int y, int z) {
        boolean goesOn = false;
        for (int way = 0; way <= Sides.DOWN; way++) {
            if (SeepSearch.isEntry(world, x, y, z, way) && world.level(x, y, z) > 0) {
                goesOn |= seepInto(world, x, y, z, way);
            }
        }
        if (goesOn) {
            world.wake(x, y, z);
        }
    }

    /** @return whether something can still follow */
    private boolean seepInto(IRuleWorld world, int x, int y, int z, int way) {
        long block = CoordinatePacker.pack(x + Sides.DX[way], y + Sides.DY[way], z + Sides.DZ[way]);
        if (clock.isResting(block)) {
            return true;
        }
        if (!findsTarget(world, x, y, z, way)
            || !flowRules.move(world, x, y, z, target.foundX, target.foundY, target.foundZ, 1)) {
            return false;
        }
        clock.rest(block, ticksPerStep.getAsInt());
        return true;
    }

    /** Would something seep away from here if there was time for it? Moves nothing. */
    public boolean canSeep(IRuleWorld world, int x, int y, int z) {
        if (world.level(x, y, z) <= 0) {
            return false;
        }
        for (int way = 0; way <= Sides.DOWN; way++) {
            if (SeepSearch.isEntry(world, x, y, z, way) && findsTarget(world, x, y, z, way)) {
                return true;
            }
        }
        return false;
    }

    private boolean findsTarget(IRuleWorld world, int x, int y, int z, int way) {
        target.begin(world, y, world.level(x, y, z));
        return search
            .follow(world, x + Sides.DX[way], y + Sides.DY[way], z + Sides.DZ[way], world.random(Sides.COUNT), target);
    }

    /** The first spot that takes something from the water in front. */
    private final class Target implements SeepSearch.Visitor {

        private IRuleWorld world;
        private int height;
        private int level;
        int foundX;
        int foundY;
        int foundZ;

        void begin(IRuleWorld newWorld, int newHeight, int newLevel) {
            world = newWorld;
            height = newHeight;
            level = newLevel;
        }

        /** Further down any room is enough, at the same height it takes a difference, just as with flowing. */
        @Override
        public boolean visit(int x, int y, int z) {
            int there = world.level(x, y, z);
            boolean takesSome = there != IRuleWorld.WALL
                && (y < height ? there < IRuleWorld.FULL : level - there >= minDifference);
            if (takesSome) {
                foundX = x;
                foundY = y;
                foundZ = z;
            }
            return takesSome;
        }
    }
}
