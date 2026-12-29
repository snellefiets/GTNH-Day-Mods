package com.snellefiets.daywaterflows.sealing;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static com.snellefiets.daywaterflows.flow.IRuleWorld.WALL;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.flow.FlowRules;
import com.snellefiets.daywaterflows.flow.SeepRules;
import com.snellefiets.daywaterflows.flow.TestWorld;

/**
 * Always 5 x 5 chunks, four pieces high. Only the 9 in the middle are released, because those at the edge never have
 * all neighbors. In between it flows, as in the game.
 */
class SealingRulesTest {

    private static final int CHUNK = SealingRules.SIZE;
    private static final int CHUNKS = 5;
    private static final int WIDTH = CHUNKS * CHUNK;
    private static final int HEIGHT = 4 * SealingRules.HEIGHT;
    private static final int ENOUGH = 100_000;
    private static final int DISTANCE = 8;
    private static final int TICKS_PER_STEP = 5;

    private final FlowRules flowRules = new FlowRules(2, 4, 8);
    private final SealingRules sealingRules = new SealingRules(DISTANCE);

    /** An ocean above a cavity, plus a shaft exactly on a chunk border. */
    @Test
    void anOceanAboveACaveStaysFull() {
        NumberWorld world = new NumberWorld(1);
        world.fill(0, HEIGHT, WALL);
        world.fill(10, 20, FULL);
        world.box(20, 4, 20, 60, 9, 60, 0);
        for (int x = 24; x < 58; x += 3) {
            world.box(x, 9, x, x + 1, 10, x + 1, 0);
        }
        world.box(31, 9, 40, 33, 10, 41, 0);
        long sources = world.sources();
        world.releaseAll(new Random(1), 0);
        assertEquals(12 + 2, world.placed);
        assertEquals(sources, world.sources());
        assertEquals(0, world.open);
    }

    /** It stays open, runs out once, and its 8 steps lie below afterwards. */
    @Test
    void aSingleSourceRunsOut() {
        NumberWorld world = new NumberWorld(2);
        world.fill(0, HEIGHT, WALL);
        world.box(30, 5, 30, 50, 15, 50, 0);
        world.set(29, 12, 40, FULL);
        world.releaseAll(new Random(2), 0);
        assertEquals(0, world.placed);
        assertEquals(1, world.open);
        assertEquals(0, world.actual(29, 12, 40));
        assertEquals(8, world.sum(5, 6));
    }

    /** Flowing and falling parts are removed, afterwards there are exactly 8 steps per source. */
    @Test
    void oldFlowDisappears() {
        NumberWorld world = new NumberWorld(3);
        world.fill(0, 5, WALL);
        // A single source on flat ground, the way Minecraft spreads it
        for (int x = 33; x <= 47; x++) {
            for (int z = 33; z <= 47; z++) {
                int level = FULL - Math.abs(x - 40) - Math.abs(z - 40);
                world.set(x, 5, z, Math.max(0, level));
            }
        }
        world.releaseAll(new Random(3), 0);
        assertEquals(0, world.placed);
        assertEquals(8, world.sum(0, HEIGHT));
    }

    /** A wreck stays tight even if it has holes. */
    @Test
    void aWreckStaysDryInside() {
        NumberWorld world = new NumberWorld(4);
        world.fill(0, 4, WALL);
        world.fill(4, 24, FULL);
        world.box(30, 6, 34, 50, 14, 44, WALL);
        world.box(31, 7, 35, 49, 13, 43, 0);
        world.box(30, 8, 38, 31, 10, 40, 0);
        world.box(40, 13, 38, 42, 14, 39, 0);
        long sources = world.sources();
        world.releaseAll(new Random(4), 0);
        assertEquals(sources, world.sources());
        // 4 in the hull and 2 in the deck
        assertEquals(6, world.placed);
        world.check(31, 7, 35, 49, 13, 43, 0);
    }

    /** Arbitrary caves, arbitrary order, and it flows in between: No body of water loses a step. */
    @Test
    void noWatersRunOut() {
        Random random = new Random(5);
        for (int attempt = 0; attempt < 25; attempt++) {
            NumberWorld world = new NumberWorld(attempt);
            world.randomize(random);
            List<int[]> waters = new ArrayList<>();
            long expected = 0;
            for (int x = CHUNK; x < WIDTH - CHUNK; x++) {
                for (int z = CHUNK; z < WIDTH - CHUNK; z++) {
                    for (int y = 0; y < HEIGHT; y++) {
                        if (world.actual(x, y, z) == FULL) {
                            expected += FULL;
                            if (world.touchesAnother(x, y, z)) {
                                waters.add(new int[] { x, y, z });
                            }
                        }
                    }
                }
            }
            assertTrue(waters.size() > 1000);
            world.releaseAll(random, 60);
            for (int[] pos : waters) {
                assertEquals(FULL, world.actual(pos[0], pos[1], pos[2]), "ran out in world " + attempt);
            }
            assertEquals(expected, world.sumInside(), "world " + attempt);
        }
    }

    /** The fences of a ruin beside a lake, arbitrary caves, arbitrary order: Nothing seeps away. */
    @Test
    void nothingSeepsAwayThroughGaps() {
        Random random = new Random(8);
        for (int attempt = 0; attempt < 15; attempt++) {
            NumberWorld world = new NumberWorld(attempt);
            world.randomize(random);
            // A single source behind a gap runs out, and then there would be room. So here are none
            List<int[]> waters = new ArrayList<>();
            for (int x = 0; x < WIDTH; x++) {
                for (int z = 0; z < WIDTH; z++) {
                    for (int y = 0; y < HEIGHT; y++) {
                        if (world.actual(x, y, z) == FULL) {
                            if (!world.touchesAnother(x, y, z)) {
                                world.set(x, y, z, WALL);
                            } else if (world.isInside(x, z)) {
                                waters.add(new int[] { x, y, z });
                            }
                        } else if (world.actual(x, y, z) == WALL && random.nextInt(4) == 0) {
                            world.world.setLeaky(x, y, z);
                        }
                    }
                }
            }
            world.seep();
            world.releaseAll(random, 60);
            for (int[] pos : waters) {
                assertEquals(FULL, world.actual(pos[0], pos[1], pos[2]), "seeped away in world " + attempt);
            }
        }
    }

    /** The border of the lake is also the border between two chunks. No matter which one comes first. */
    @Test
    void aFenceAtTheBorderOfTwoChunks() {
        for (int first = 16; first <= 32; first += 16) {
            NumberWorld world = new NumberWorld(9);
            world.fill(0, HEIGHT, WALL);
            world.box(20, 10, 20, 31, 12, 28, FULL);
            world.box(32, 8, 20, 40, 12, 28, 0);
            world.world.setLeaky(31, 11, 24);
            world.seep();
            world.release(first, 16);
            world.release(48 - first, 16);
            assertEquals(1, world.placed, "first " + first);
            assertEquals(WALL, world.actual(32, 11, 24), "first " + first);
            assertTrue(world.world.hasGap(31, 11, 24, 0), "the fence is still there");
        }
    }

    /** If someone has already dug next door, it may run out there. A border only comes on first contact. */
    @Test
    void aReadyNeighborStaysUntouched() {
        NumberWorld world = new NumberWorld(7);
        world.fill(0, HEIGHT, WALL);
        // A lake on both sides of the border between the chunk from 16 and the one from 32
        world.box(28, 10, 20, 36, 14, 28, FULL);
        world.release(16, 16);
        // In the finished chunk next to water in the new one, and in the new one next to water in the finished one
        world.box(31, 14, 20, 32, 15, 28, FULL);
        world.box(32, 14, 20, 33, 15, 28, 0);
        world.box(31, 10, 24, 32, 11, 25, 0);
        world.release(32, 16);
        assertEquals(0, world.placed);
        world.check(32, 14, 20, 33, 15, 28, 0);
        world.check(31, 10, 24, 32, 11, 25, 0);
    }

    /** A liquid that gets no border only loses its old flowing. All sources stay open. */
    @Test
    void withoutSealingEverythingStaysOpen() {
        NumberWorld world = new NumberWorld(6);
        world.fill(0, 5, WALL);
        world.box(38, 5, 38, 42, 6, 42, FULL);
        world.set(37, 5, 40, 7);
        world.needsSeal = false;
        world.releaseAll(new Random(6), 0);
        assertEquals(0, world.placed);
        assertEquals(16, world.open);
        assertEquals(16 * FULL, world.sum(0, HEIGHT));
        assertTrue(world.actual(38, 5, 38) < FULL);
    }

    /** What is ready for water stays the way it is, even if something new is added next door. */
    @Test
    void onlyWhatIsMissingIsCaughtUp() {
        BlockRow world = new BlockRow(1, 1, 1, -1, 0, 0, 2, 2, -2, 0, 1, 2, 2);
        sealingRules.process(world, 0, 0, 0);
        assertArrayEquals(new int[] { 1, 1, -1, 0, 9, 2, 2, 9, 0, 1, 2, 2 }, world.row);
        assertEquals(0, world.cleared);
        assertEquals(2, world.solid);
    }

    /** Creosote that once ran next to a lake is removed like old water. A border has to go there then. */
    @Test
    void oldFlowNextDoorDoesNotHoldTight() {
        BlockRow world = new BlockRow(3, -2, 1, 1, -2, 0, -2);
        sealingRules.process(world, 0, 0, 0);
        assertArrayEquals(new int[] { 9, 1, 1, 9, 0, 0 }, world.row);
        assertEquals(2, world.solid);
    }

    /** If the creosote may flow here already, it is a real amount. Then it stays. */
    @Test
    void aRealAmountNextDoorStays() {
        BlockRow world = new BlockRow(2, -2, 1, 1, -2, 0, -2);
        sealingRules.process(world, 0, 0, 0);
        assertArrayEquals(new int[] { -2, 1, 1, -2, 0, -2 }, world.row);
        assertEquals(0, world.solid + world.cleared);
    }

    /**
     * A row of blocks, everything around is solid. 1 and -1 are water, 2 and -2 another liquid, 0 is free and 9 solid.
     */
    private static final class BlockRow implements ISealingWorld {

        private final int readyLiquid;
        private final int[] row;
        private int cleared;
        private int solid;

        /** @param readyLiquid this liquid already has the sealing behind it */
        private BlockRow(int readyLiquid, int... order) {
            this.readyLiquid = readyLiquid;
            this.row = order;
        }

        private int at(int x, int y, int z) {
            return y == 0 && z == 0 && x >= 0 && x < row.length ? row[x] : 9;
        }

        @Override
        public int read(int x, int y, int z) {
            return at(x, y, z) == 9 ? NONE : at(x, y, z);
        }

        @Override
        public boolean isFree(int x, int y, int z) {
            return at(x, y, z) == 0;
        }

        @Override
        public boolean isOpen(int x, int y, int z, int side) {
            return false;
        }

        @Override
        public boolean isReady(int liquid, int x, int z) {
            return liquid == readyLiquid;
        }

        @Override
        public boolean needsSeal(int liquid) {
            return true;
        }

        @Override
        public void clear(int x, int y, int z) {
            cleared++;
            row[x] = 0;
        }

        @Override
        public void seal(int x, int y, int z) {
            solid++;
            row[x] = 9;
        }

        @Override
        public void staysOpen(int x, int y, int z) {}
    }

    /** A grid of numbers with chunks that are first sealed and then released. */
    private final class NumberWorld implements ISealingWorld {

        private final TestWorld world;
        private final boolean[] ready = new boolean[CHUNKS * CHUNKS];
        private final List<int[]> openSpots = new ArrayList<>();
        boolean needsSeal = true;
        int placed;
        int open;

        NumberWorld(long seed) {
            world = new TestWorld(WIDTH, HEIGHT, WIDTH, seed);
            world.lock(0, WIDTH, 0, WIDTH, true);
        }

        /** From now on it also seeps through blocks with gaps. */
        void seep() {
            world.seepWith(new SeepRules(flowRules, 2, DISTANCE, () -> TICKS_PER_STEP));
        }

        boolean isInside(int x, int z) {
            return x >= CHUNK && x < WIDTH - CHUNK && z >= CHUNK && z < WIDTH - CHUNK;
        }

        void releaseAll(Random random, int roundsBetween) {
            List<int[]> order = new ArrayList<>();
            for (int x = 1; x < CHUNKS - 1; x++) {
                for (int z = 1; z < CHUNKS - 1; z++) {
                    order.add(new int[] { x, z });
                }
            }
            Collections.shuffle(order, random);
            for (int[] chunk : order) {
                release(chunk[0] * CHUNK, chunk[1] * CHUNK);
                world.untilCalm(flowRules, roundsBetween == 0 ? 0 : random.nextInt(roundsBetween));
            }
            world.untilCalm(flowRules, ENOUGH);
        }

        private void release(int fromX, int fromZ) {
            openSpots.clear();
            for (int y = 0; y < HEIGHT; y += SealingRules.HEIGHT) {
                sealingRules.process(this, fromX, y, fromZ);
            }
            ready[fromZ / CHUNK * CHUNKS + fromX / CHUNK] = true;
            world.lock(fromX, fromX + CHUNK, fromZ, fromZ + CHUNK, false);
            open += openSpots.size();
            for (int x = fromX - 1; x <= fromX + CHUNK; x++) {
                for (int z = fromZ - 1; z <= fromZ + CHUNK; z++) {
                    boolean inside = x > fromX && x < fromX + CHUNK - 1 && z > fromZ && z < fromZ + CHUNK - 1;
                    for (int y = 0; y < HEIGHT; y++) {
                        if (flowRules.canFlow(world, x, y, z)) {
                            world.wake(x, y, z);
                            assertTrue(!inside || isKnownOpen(x, y, z), "The rules forgot an open source");
                        }
                    }
                }
            }
        }

        private boolean isKnownOpen(int x, int y, int z) {
            return openSpots.stream()
                .anyMatch(pos -> pos[0] == x && pos[1] == y && pos[2] == z);
        }

        void randomize(Random random) {
            for (int x = 0; x < WIDTH; x++) {
                for (int z = 0; z < WIDTH; z++) {
                    for (int y = 0; y < HEIGHT; y++) {
                        int roll = random.nextInt(1000);
                        set(x, y, z, roll < 450 ? WALL : roll < 455 ? FULL : roll < 470 ? 1 + roll % 7 : 0);
                    }
                }
            }
            for (int lake = 0; lake < 25; lake++) {
                int radius = 2 + random.nextInt(7);
                int centerX = random.nextInt(WIDTH);
                int centerZ = random.nextInt(WIDTH);
                int top = random.nextInt(HEIGHT);
                for (int x = Math.max(0, centerX - radius); x <= Math.min(WIDTH - 1, centerX + radius); x++) {
                    for (int z = Math.max(0, centerZ - radius); z <= Math.min(WIDTH - 1, centerZ + radius); z++) {
                        int distance = (x - centerX) * (x - centerX) + (z - centerZ) * (z - centerZ);
                        for (int y = Math.max(0, top - radius / 2); distance <= radius * radius && y <= top; y++) {
                            set(x, y, z, FULL);
                        }
                    }
                }
            }
        }

        void set(int x, int y, int z, int level) {
            world.set(x, y, z, level);
        }

        int actual(int x, int y, int z) {
            return world.actual(x, y, z);
        }

        /** The to values are not included anymore. */
        void box(int fromX, int fromY, int fromZ, int toX, int toY, int toZ, int level) {
            for (int y = fromY; y < toY; y++) {
                for (int z = fromZ; z < toZ; z++) {
                    for (int x = fromX; x < toX; x++) {
                        set(x, y, z, level);
                    }
                }
            }
        }

        void fill(int fromY, int toY, int level) {
            box(0, fromY, 0, WIDTH, toY, WIDTH, level);
        }

        void check(int fromX, int fromY, int fromZ, int toX, int toY, int toZ, int level) {
            for (int y = fromY; y < toY; y++) {
                for (int z = fromZ; z < toZ; z++) {
                    for (int x = fromX; x < toX; x++) {
                        assertEquals(level, actual(x, y, z), x + ", " + y + ", " + z);
                    }
                }
            }
        }

        boolean touchesAnother(int x, int y, int z) {
            return actual(x - 1, y, z) == FULL || actual(x + 1, y, z) == FULL
                || actual(x, y - 1, z) == FULL
                || actual(x, y + 1, z) == FULL
                || actual(x, y, z - 1) == FULL
                || actual(x, y, z + 1) == FULL;
        }

        long sources() {
            long sum = 0;
            for (int y = 0; y < HEIGHT; y++) {
                for (int z = 0; z < WIDTH; z++) {
                    for (int x = 0; x < WIDTH; x++) {
                        sum += actual(x, y, z) == FULL ? 1 : 0;
                    }
                }
            }
            return sum;
        }

        long sum(int fromY, int toY) {
            return sum(0, WIDTH, fromY, toY);
        }

        long sumInside() {
            return sum(CHUNK, WIDTH - CHUNK, 0, HEIGHT);
        }

        private long sum(int from, int to, int fromY, int toY) {
            long sum = 0;
            for (int y = fromY; y < toY; y++) {
                for (int z = from; z < to; z++) {
                    for (int x = from; x < to; x++) {
                        sum += Math.max(0, actual(x, y, z));
                    }
                }
            }
            return sum;
        }

        @Override
        public int read(int x, int y, int z) {
            int level = actual(x, y, z);
            return level <= 0 ? NONE : level == FULL ? 1 : -1;
        }

        @Override
        public boolean isFree(int x, int y, int z) {
            return actual(x, y, z) == 0;
        }

        /** Also where nothing may flow yet. */
        @Override
        public boolean isOpen(int x, int y, int z, int side) {
            return world.hasGap(x, y, z, side);
        }

        @Override
        public boolean isReady(int liquid, int x, int z) {
            return ready[z / CHUNK * CHUNKS + x / CHUNK];
        }

        @Override
        public boolean needsSeal(int liquid) {
            return needsSeal;
        }

        @Override
        public void clear(int x, int y, int z) {
            set(x, y, z, 0);
        }

        @Override
        public void seal(int x, int y, int z) {
            set(x, y, z, WALL);
            placed++;
        }

        @Override
        public void staysOpen(int x, int y, int z) {
            openSpots.add(new int[] { x, y, z });
        }
    }
}
