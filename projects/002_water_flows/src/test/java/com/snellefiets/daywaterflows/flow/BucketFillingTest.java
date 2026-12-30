package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.displacement.RoomSearch;

class BucketFillingTest {

    private static final int WALL = IRuleWorld.WALL;
    private static final int FULL = IRuleWorld.FULL;

    private final FlowRules rules = new FlowRules(2, 4, 8);
    private final RoomSearch roomSearch = new RoomSearch(200);

    /** Gather, take the full block, wait until everything stands still. */
    private boolean takeBucket(TestWorld world, int x, int y, int z) {
        return takeBucket(world, x, y, z, 0);
    }

    private boolean takeBucket(TestWorld world, int x, int y, int z, int range) {
        long before = world.sum();
        BucketFilling filling = BucketFilling.begin(world, x, y, z, range);
        assertEquals(before, world.sum());
        if (filling == null) {
            return false;
        }
        assertEquals(FULL, world.level(x, y, z));
        world.set(x, y, z, 0);
        filling.wake(rules);
        world.untilCalm(rules, 1000);
        assertEquals(before - FULL, world.sum());
        return true;
    }

    /** Full 2x2 basin, exactly 4 buckets. */
    @Test
    void exactlyFourBuckets() {
        TestWorld world = new TestWorld(2, 2, 2);
        world.fill(0, 1, FULL);
        for (int bucket = 1; bucket <= 4; bucket++) {
            // Always at the same corner. Sideways it only flows from 2 steps of difference on, so only roughly the same
            assertTrue(takeBucket(world, 0, 0, 0), bucket + ". bucket");
            for (int corner = 0; corner < 4; corner++) {
                assertTrue(
                    Math.abs(world.level(corner & 1, 0, corner >> 1) - (FULL - 2 * bucket)) <= 1,
                    bucket + ". bucket");
            }
        }
        assertEquals(0, world.sum());
        assertNull(BucketFilling.begin(world, 0, 0, 0, 0));
    }

    /** There is too little, and not a drop moves. */
    @Test
    void puddle() {
        TestWorld world = new TestWorld(5, 1, 5);
        world.set(2, 0, 2, 3);
        world.set(1, 0, 1, 2);
        world.set(3, 0, 2, 2);
        // Too far away does not count
        world.set(4, 0, 2, 5);
        int[] before = world.all();
        assertNull(BucketFilling.begin(world, 2, 0, 2, 0));
        assertArrayEquals(before, world.all());
        // From here it is enough
        assertTrue(takeBucket(world, 3, 0, 2));
    }

    /** Whoever clicks an empty spot gets nothing, even if there is enough beside it. */
    @Test
    void emptySpot() {
        TestWorld world = new TestWorld(3, 1, 3);
        world.fill(0, 1, FULL);
        world.set(1, 0, 1, 0);
        assertNull(BucketFilling.begin(world, 1, 0, 1, 0));
        assertEquals(0, world.level(1, 0, 1));
    }

    /** A floating spot without neighbors gets something from the block below. */
    @Test
    void fromBelowToo() {
        TestWorld world = new TestWorld(1, 3, 1);
        world.set(0, 1, 0, 1);
        world.set(0, 0, 0, FULL);
        assertNotNull(BucketFilling.begin(world, 0, 1, 0, 0));
        assertArrayEquals(new int[] { 1, FULL, 0 }, world.all());
        // What is above it does not count
        world = new TestWorld(1, 3, 1);
        world.set(0, 0, 0, 4);
        world.set(0, 1, 0, 7);
        assertNull(BucketFilling.begin(world, 0, 0, 0, 0));
    }

    /** Always from the one that is fullest right now, so that no hole appears without need. */
    @Test
    void fromTheFullest() {
        TestWorld world = new TestWorld(3, 1, 1);
        world.set(0, 0, 0, 3);
        world.set(1, 0, 0, 4);
        world.set(2, 0, 0, 6);
        assertNotNull(BucketFilling.begin(world, 1, 0, 0, 0));
        assertArrayEquals(new int[] { 2, FULL, 3 }, world.all());
    }

    /** It is taken across a solid corner. What is beside it there has to follow. */
    @Test
    void waterFollowsThereToo() {
        TestWorld world = new TestWorld(3, 1, 3);
        world.fill(0, 1, WALL);
        world.set(2, 0, 2, 1);
        world.set(1, 0, 1, FULL);
        world.set(0, 0, 1, FULL);
        assertTrue(takeBucket(world, 2, 0, 2));
        assertEquals(9, world.level(0, 0, 1) + world.level(1, 0, 1));
        assertTrue(Math.abs(world.level(0, 0, 1) - world.level(1, 0, 1)) <= 1);
    }

    /** A protection mod says no: afterwards everything is exactly as it was before. */
    @Test
    void putBack() {
        Random random = new Random(11);
        int filled = 0;
        for (int attempt = 0; attempt < 2000; attempt++) {
            TestWorld world = randomWorld(random);
            int[] before = world.all();
            BucketFilling filling = BucketFilling.begin(world, 1, 1, 1, 0);
            if (filling != null) {
                filled++;
                assertEquals(FULL, world.level(1, 1, 1));
                filling.putBack();
            }
            assertArrayEquals(before, world.all());
        }
        assertTrue(filled > 500 && filled < 1900, "filled: " + filled);
    }

    private static TestWorld randomWorld(Random random) {
        TestWorld world = new TestWorld(3, 3, 3);
        int walls = random.nextInt(100);
        int max = 1 + random.nextInt(FULL);
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                for (int z = 0; z < 3; z++) {
                    world.set(x, y, z, random.nextInt(100) < walls ? WALL : random.nextInt(max + 1));
                }
            }
        }
        return world;
    }

    /** Fill and empty ten times, the sum is the same again. */
    @Test
    void tenTimesBackAndForth() {
        TestWorld world = new TestWorld(5, 3, 5);
        world.fill(0, 1, 5);
        long sum = world.sum();
        Random random = new Random(1);
        for (int turn = 0; turn < 10; turn++) {
            assertTrue(takeBucket(world, random.nextInt(5), 0, random.nextInt(5)));
            assertEquals(0, roomSearch.spread(world, random.nextInt(5), 0, random.nextInt(5), FULL, true));
            world.untilCalm(rules, 1000);
            assertEquals(sum, world.sum());
        }
    }

    // Collecting further out ------------------------------------------------------------------

    /** A channel with 9 times 1/8. Right beside it there are only 3. */
    @Test
    void channel() {
        TestWorld world = new TestWorld(9, 1, 1);
        world.fill(0, 1, 1);
        assertNull(BucketFilling.begin(world, 4, 0, 0, 0));
        assertEquals(9, world.sum());
        assertTrue(takeBucket(world, 4, 0, 0, 8));
        assertEquals(1, world.sum());
        assertNull(BucketFilling.begin(world, 4, 0, 0, 8));
    }

    /** The nearest first: the full block at the very outside only gives what is still missing then. */
    @Test
    void theNearestFirst() {
        TestWorld world = new TestWorld(5, 1, 1);
        int[] levels = { 1, 1, 1, 2, FULL };
        for (int x = 0; x < 5; x++) {
            world.set(x, 0, 0, levels[x]);
        }
        assertNotNull(BucketFilling.begin(world, 0, 0, 0, 8));
        assertArrayEquals(new int[] { FULL, 0, 0, 0, 5 }, world.all());
    }

    /** What is not connected or too far away does not count. */
    @Test
    void separatedOrTooFarAway() {
        TestWorld world = new TestWorld(12, 1, 1);
        world.fill(0, 1, 0);
        world.set(0, 0, 0, 1);
        world.set(1, 0, 0, 1);
        world.set(3, 0, 0, FULL);
        assertNull(BucketFilling.begin(world, 0, 0, 0, 8));
        // One gap less, and it is enough
        world.set(2, 0, 0, 1);
        int[] before = world.all();
        BucketFilling filling = BucketFilling.begin(world, 0, 0, 0, 8);
        assertNotNull(filling);
        filling.putBack();
        assertArrayEquals(before, world.all());
        // Only 1/8 each on 8 steps, the full block after them is one too many. Only the first 9 count
        world.fill(0, 1, 0);
        world.set(0, 0, 0, 1);
        world.set(1, 0, 0, 1);
        world.set(2, 0, 0, FULL);
        assertNotNull(BucketFilling.begin(world, 0, 0, 0, 2));
        world.fill(0, 1, 0);
        world.set(0, 0, 0, 1);
        world.set(1, 0, 0, 1);
        world.set(2, 0, 0, 1);
        world.set(3, 0, 0, FULL);
        assertNull(BucketFilling.begin(world, 0, 0, 0, 2));
    }

    /** Random water levels against a second, simpler calculation: the bucket gets full exactly when there is enough. */
    @Test
    void randomAgainstSecondCalculation() {
        Random random = new Random(5);
        int[] counts = new int[3];
        for (int attempt = 0; attempt < 4_000; attempt++) {
            TestWorld world = patchyWorld(random, attempt);
            int range = random.nextInt(5);
            int[] before = world.all();
            boolean near = count(world, 0) >= FULL;
            boolean expected = near || count(world, range) >= FULL;
            counts[near ? 0 : expected ? 1 : 2]++;
            BucketFilling filling = BucketFilling.begin(world, 3, 1, 3, range);
            assertEquals(expected, filling != null, "attempt " + attempt);
            if (filling == null) {
                assertArrayEquals(before, world.all());
                continue;
            }
            assertEquals(FULL, world.level(3, 1, 3));
            filling.putBack();
            assertArrayEquals(before, world.all());
        }
        assertTrue(
            counts[0] > 200 && counts[1] > 200 && counts[2] > 200,
            counts[0] + " " + counts[1] + " " + counts[2]);
    }

    /** Water, walls and dry spots at random, always with 1/8 in the middle. */
    private static TestWorld patchyWorld(Random random, int seed) {
        TestWorld world = new TestWorld(7, 3, 7, seed);
        int wet = 10 + random.nextInt(80);
        int walls = random.nextInt(40);
        int max = 1 + random.nextInt(3);
        for (int x = 0; x < 7; x++) {
            for (int y = 0; y < 3; y++) {
                for (int z = 0; z < 7; z++) {
                    int roll = random.nextInt(100);
                    world.set(x, y, z, roll < wet ? 1 + random.nextInt(max) : roll < wet + walls ? WALL : 0);
                }
            }
        }
        world.set(3, 1, 3, 1);
        return world;
    }

    // The mop bucket, content with less -------------------------------------------------------

    /** Three blocks with 1/8 each, a bucket gets nothing here. */
    @Test
    void gathersAWholePuddle() {
        TestWorld world = new TestWorld(3, 1, 1);
        world.fill(0, 1, 1);
        BucketFilling.gather(world, 0, 0, 0, 8, FULL);
        assertArrayEquals(new int[] { 3, 0, 0 }, world.all());
    }

    /** What is wanted is there already, so nothing around it moves. */
    @Test
    void theClickedBlockComesFirst() {
        TestWorld world = new TestWorld(3, 1, 1);
        world.fill(0, 1, 4);
        BucketFilling.gather(world, 1, 0, 0, 8, 3);
        assertArrayEquals(new int[] { 4, 4, 4 }, world.all());
        BucketFilling.gather(world, 1, 0, 0, 8, 5);
        assertEquals(5, world.level(1, 0, 0));
        assertEquals(12, world.sum());
    }

    @Test
    void gathersNothingAtADrySpot() {
        TestWorld world = new TestWorld(3, 1, 1);
        world.set(0, 0, 0, 5);
        int[] before = world.all();
        BucketFilling.gather(world, 1, 0, 0, 8, FULL);
        assertArrayEquals(before, world.all());
    }

    /** Against the same second calculation as the bucket. Nothing gets lost, and putting back restores everything. */
    @Test
    void gathersEverythingWithinReach() {
        Random random = new Random(6);
        int partial = 0;
        for (int attempt = 0; attempt < 4_000; attempt++) {
            TestWorld world = patchyWorld(random, attempt);
            int range = random.nextInt(5);
            int wanted = 1 + random.nextInt(FULL);
            int within = Math.max(count(world, 0), count(world, range));
            int[] before = world.all();
            long sum = world.sum();
            BucketFilling filling = BucketFilling.gather(world, 3, 1, 3, range, wanted);
            assertEquals(Math.min(wanted, within), world.level(3, 1, 3), "attempt " + attempt);
            assertEquals(sum, world.sum());
            partial += within < wanted ? 1 : 0;
            filling.putBack();
            assertArrayEquals(before, world.all());
        }
        assertTrue(partial > 200, "partial: " + partial);
    }

    /** Everything near, plus everything wet that is connected within at most this many steps. */
    private static int count(TestWorld world, int range) {
        int[][][] steps = new int[7][3][7];
        for (int[][] layer : steps) {
            for (int[] row : layer) {
                java.util.Arrays.fill(row, 99);
            }
        }
        steps[3][1][3] = 0;
        for (int turn = 0; turn < range; turn++) {
            for (int n = 0; n < 7 * 3 * 7; n++) {
                int x = n / 21;
                int y = n / 7 % 3;
                int z = n % 7;
                for (int m = 0; m < 7 * 3 * 7 && world.level(x, y, z) > 0; m++) {
                    int distance = Math.abs(m / 21 - x) + Math.abs(m / 7 % 3 - y) + Math.abs(m % 7 - z);
                    if (distance == 1) {
                        steps[x][y][z] = Math.min(steps[x][y][z], steps[m / 21][m / 7 % 3][m % 7] + 1);
                    }
                }
            }
        }
        int sum = 0;
        for (int x = 0; x < 7; x++) {
            for (int y = 0; y < 3; y++) {
                for (int z = 0; z < 7; z++) {
                    boolean near = y == 1 && Math.abs(x - 3) <= 1 && Math.abs(z - 3) <= 1 || y == 0 && x == 3 && z == 3;
                    if (near || steps[x][y][z] <= range) {
                        sum += Math.max(0, world.level(x, y, z));
                    }
                }
            }
        }
        return sum;
    }
}
