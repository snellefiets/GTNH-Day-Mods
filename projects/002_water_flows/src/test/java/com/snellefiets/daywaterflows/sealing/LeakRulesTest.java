package com.snellefiets.daywaterflows.sealing;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static com.snellefiets.daywaterflows.flow.IRuleWorld.WALL;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.displacement.RoomSearch;
import com.snellefiets.daywaterflows.flow.FlowRules;
import com.snellefiets.daywaterflows.flow.TestWorld;

/** Lakes of numbers that are draining while someone is sealing them. After every step the amount has to add up. */
class LeakRulesTest {

    private static final int ENOUGH = 100_000;
    /** Rounds until there is another look below the closed leaks. One round takes 5 ticks. */
    private static final int SETTLED = LeakSealer.SETTLED / 5;

    private final FlowRules flowRules = new FlowRules(2, 4, 8);
    private final LeakRules leakRules = new LeakRules(8);
    private final RoomSearch roomSearch = new RoomSearch(200);
    private boolean tooWide;

    /**
     * As in the game: Every spot at which something moves gets a turn once. A placed block displaces what stands there.
     *
     * @return the placed blocks
     */
    private List<int[]> seal(TestWorld world) {
        return seal(world, Integer.MAX_VALUE);
    }

    /** The command comes once more while what has run out is spreading below. */
    private List<int[]> sealAgainAtOnce(TestWorld world) {
        return onePass(world, Integer.MAX_VALUE);
    }

    /** @param perTick after this many blocks the time is up, and it flows one more round */
    private List<int[]> seal(TestWorld world, int perTick) {
        leakRules.forgetSpill();
        return onePass(world, perTick);
    }

    private List<int[]> onePass(TestWorld world, int perTick) {
        int soFar = 0;
        long before = world.sum();
        long remaining = 0;
        tooWide = false;
        List<int[]> placed = new ArrayList<>();
        leakRules.begin();
        // From top to bottom, so that a lake gets its turn before the pond below it
        for (int y = world.height - 1; y >= 0; y--) {
            for (int z = 0; z < world.depth; z++) {
                for (int x = 0; x < world.width; x++) {
                    if (++soFar % perTick == 0) {
                        world.round(flowRules);
                        leakRules.goOn();
                    }
                    if (!flowRules.canFlow(world, x, y, z)) {
                        continue;
                    }
                    int blocks;
                    do {
                        blocks = leakRules.search(world, x, y, z);
                        tooWide |= blocks == LeakRules.TOO_WIDE;
                        for (int i = 0; i < blocks; i++) {
                            int[] pos = { leakRules.x(i), leakRules.y(i), leakRules.z(i) };
                            int level = world.level(pos[0], pos[1], pos[2]);
                            assertTrue(level != WALL, "something is already there");
                            world.set(pos[0], pos[1], pos[2], WALL);
                            remaining += roomSearch.spread(world, pos[0], pos[1], pos[2], level, true);
                            placed.add(pos);
                        }
                        while (leakRules.trace(world, 100)) {
                            // In the game this spreads over several ticks
                        }
                    } while (blocks > 0);
                }
            }
        }
        assertEquals(before, world.sum() + remaining, "amount");
        return placed;
    }

    private static void box(TestWorld world, int x0, int y0, int z0, int x1, int y1, int z1, int level) {
        for (int y = y0; y < y1; y++) {
            for (int z = z0; z < z1; z++) {
                for (int x = x0; x < x1; x++) {
                    world.set(x, y, z, level);
                }
            }
        }
    }

    private static long sum(TestWorld world, int x0, int y0, int z0, int x1, int y1, int z1) {
        long sum = 0;
        for (int y = y0; y < y1; y++) {
            for (int z = z0; z < z1; z++) {
                for (int x = x0; x < x1; x++) {
                    sum += Math.max(0, world.level(x, y, z));
                }
            }
        }
        return sum;
    }

    /** Lake 20 x 5 x 20 at height 10, a cave below, everything else solid. Air above. */
    private static TestWorld lakeAboveCave(long seed) {
        TestWorld world = new TestWorld(30, 18, 30, seed);
        world.fill(0, 15, WALL);
        world.fill(15, 18, 0);
        box(world, 5, 10, 5, 25, 15, 25, FULL);
        box(world, 3, 2, 3, 27, 8, 27, 0);
        return world;
    }

    private void wakeAll(TestWorld world) {
        for (int y = 0; y < world.height; y++) {
            for (int z = 0; z < world.depth; z++) {
                for (int x = 0; x < world.width; x++) {
                    world.wake(x, y, z);
                }
            }
        }
    }

    private void rounds(TestWorld world, int amount) {
        for (int i = 0; i < amount; i++) {
            world.round(flowRules);
        }
    }

    /** No matter how long it has been running, one block is enough, namely in the hole. */
    @Test
    void holeInTheBottom() {
        for (int elapsed = 0; elapsed <= 60; elapsed += 5) {
            TestWorld world = lakeAboveCave(elapsed);
            box(world, 14, 8, 12, 15, 10, 13, 0);
            wakeAll(world);
            rounds(world, elapsed);
            List<int[]> placed = seal(world);
            assertEquals(1, placed.size(), "after " + elapsed + " rounds");
            assertArrayEquals(new int[] { 14, 9, 12 }, placed.get(0), "after " + elapsed + " rounds");
            long inLake = sum(world, 0, 10, 0, 30, 18, 30);
            wakeAll(world);
            world.untilCalm(flowRules, ENOUGH);
            assertEquals(inLake, sum(world, 0, 10, 0, 30, 18, 30));
            assertEquals(0, seal(world).size());
        }
    }

    /** An opening in the shore, 1 wide and 2 high, a slope in front of it. */
    @Test
    void holeInTheShore() {
        for (int elapsed = 0; elapsed <= 60; elapsed += 5) {
            TestWorld world = lakeAboveCave(elapsed);
            box(world, 25, 11, 14, 30, 13, 15, 0);
            box(world, 27, 5, 0, 30, 18, 30, 0);
            wakeAll(world);
            rounds(world, elapsed);
            List<int[]> placed = seal(world);
            assertTrue(placed.size() <= 2 && !placed.isEmpty(), "after " + elapsed + " rounds: " + placed.size());
            for (int[] pos : placed) {
                assertTrue(pos[0] >= 25 && pos[0] <= 27 && pos[2] == 14, "after " + elapsed + " rounds");
            }
            long inLake = sum(world, 0, 10, 0, 25, 18, 30);
            wakeAll(world);
            world.untilCalm(flowRules, ENOUGH);
            assertTrue(
                sum(world, 0, 10, 0, 25, 18, 30) >= inLake - 2 * FULL,
                "after " + elapsed
                    + " rounds: "
                    + placed.size()
                    + ", "
                    + inLake
                    + " -> "
                    + sum(world, 0, 10, 0, 25, 18, 30));
        }
    }

    /** A dam that has just disappeared completely: 10 wide, 4 high. */
    @Test
    void damBreach() {
        TestWorld world = lakeAboveCave(3);
        box(world, 25, 11, 8, 30, 18, 18, 0);
        box(world, 26, 2, 3, 30, 18, 27, 0);
        wakeAll(world);
        rounds(world, 6);
        List<int[]> placed = seal(world);
        int[] perHeight = new int[18];
        placed.forEach(pos -> perHeight[pos[1]]++);
        assertEquals(40, placed.size(), java.util.Arrays.toString(perHeight));
        assertTrue(!tooWide);
        // Wider than allowed: Then it stays open, and that is reported
        world = lakeAboveCave(3);
        box(world, 25, 10, 5, 30, 18, 25, 0);
        box(world, 26, 2, 3, 30, 18, 27, 0);
        wakeAll(world);
        rounds(world, 6);
        assertEquals(0, seal(world).size());
        assertTrue(tooWide);
    }

    /** What rests stays. Also a flat heap on open ground. */
    @Test
    void whatRestsStays() {
        for (int attempt = 0; attempt < 200; attempt++) {
            Random random = new Random(attempt);
            TestWorld world = new TestWorld(24, 8, 24, attempt);
            world.fill(0, 2, WALL);
            for (int heap = 0; heap < 6; heap++) {
                int x = random.nextInt(20);
                int z = random.nextInt(20);
                box(
                    world,
                    x,
                    2,
                    z,
                    x + 1 + random.nextInt(4),
                    3 + random.nextInt(3),
                    z + 1 + random.nextInt(4),
                    random.nextInt(3) == 0 ? WALL : FULL);
            }
            wakeAll(world);
            world.untilCalm(flowRules, ENOUGH);
            int[] before = world.all();
            assertEquals(0, seal(world).size(), "attempt " + attempt);
            assertArrayEquals(before, world.all());
        }
    }

    /** Where a bucket or two have just scooped, it simply closes up again. */
    @Test
    void dentStays() {
        for (int buckets = 1; buckets <= 3; buckets++) {
            TestWorld world = lakeAboveCave(buckets);
            box(world, 12, 14, 12, 12 + buckets, 15, 13, 0);
            box(world, 8, 12, 8, 8 + buckets, 13, 9, 0);
            assertEquals(0, seal(world).size());
        }
    }

    /** Puddles, a single source and a trickle get no border. */
    @Test
    void puddlesStay() {
        TestWorld world = new TestWorld(20, 6, 20);
        world.fill(0, 2, WALL);
        world.set(5, 2, 5, FULL);
        box(world, 12, 2, 12, 14, 3, 14, FULL);
        box(world, 0, 2, 10, 20, 3, 11, 3);
        wakeAll(world);
        for (int i = 0; i < 40; i++) {
            assertEquals(0, seal(world).size(), "after " + i + " rounds");
            world.round(flowRules);
        }
    }

    /** A waterfall into a pond: Neither the jet nor the pond below get a coat. */
    @Test
    void shaftBelowTheHoleStaysFree() {
        TestWorld world = lakeAboveCave(9);
        box(world, 14, 8, 12, 15, 10, 13, 0);
        wakeAll(world);
        rounds(world, 400);
        for (int[] pos : seal(world)) {
            assertTrue(pos[1] >= 8, "in the cave: " + pos[0] + " " + pos[1] + " " + pos[2]);
        }
    }

    /**
     * Random lakes with random holes, run for a random time. Afterwards none sinks noticeably anymore, and the next
     * time there is nothing to do.
     */
    @Test
    void randomLakes() {
        int nothing = 0;
        List<String> failures = new ArrayList<>();
        for (int attempt = 0; attempt < 600; attempt++) {
            Random random = new Random(attempt);
            TestWorld world = new TestWorld(30, 18, 30, attempt);
            world.fill(0, 15, WALL);
            world.fill(15, 18, 0);
            box(world, 3, 2, 3, 27, 7, 27, 0);
            for (int x = 5; x < 25; x++) {
                for (int z = 5; z < 25; z++) {
                    box(world, x, 9 + random.nextInt(3), z, x + 1, 15, z + 1, FULL);
                }
            }
            int holes = 1 + random.nextInt(3);
            int size = 0;
            for (int hole = 0; hole < holes; hole++) {
                int x = 6 + random.nextInt(16);
                int z = 6 + random.nextInt(16);
                int wide = 1 + random.nextInt(2);
                box(world, x, 7, z, x + wide, 12, z + wide, 0);
                size += wide * wide;
            }
            wakeAll(world);
            rounds(world, random.nextInt(50));
            List<int[]> blocks = seal(world, attempt % 2 == 0 ? Integer.MAX_VALUE : 300 + random.nextInt(3000));
            nothing += blocks.isEmpty() ? 1 : 0;
            // Once again at once, while everything is still moving below
            rounds(world, random.nextInt(20));
            int againAtOnce = seal(world).size();
            long below = sum(world, 0, 0, 0, 30, 7, 30);
            wakeAll(world);
            world.untilCalm(flowRules, ENOUGH);
            long more = sum(world, 0, 0, 0, 30, 7, 30) - below;
            int again = seal(world).size();
            if (tooWide || blocks.size() > 2 * size || more > (4 + 2 * size) * FULL || againAtOnce + again > 0) {
                failures.add(
                    "attempt " + attempt
                        + ": hole "
                        + size
                        + ", blocks "
                        + blocks.size()
                        + ", afterwards "
                        + more
                        + " steps, again "
                        + againAtOnce
                        + " and "
                        + again
                        + (tooWide ? ", too wide" : ""));
            }
        }
        assertEquals("", String.join("\n", failures));
        assertEquals(0, nothing);
    }

    /** A lake on top of a hill whose border is missing at random places. All around it goes down. */
    @Test
    void randomShores() {
        List<String> failures = new ArrayList<>();
        for (int attempt = 0; attempt < 300; attempt++) {
            Random random = new Random(attempt);
            TestWorld world = new TestWorld(40, 18, 40, attempt);
            world.fill(0, 18, 0);
            world.fill(0, 3, WALL);
            box(world, 8, 3, 8, 32, 14, 32, WALL);
            for (int x = 12; x < 28; x++) {
                for (int z = 12; z < 28; z++) {
                    box(world, x, 13, z, x + 1, 14, z + 1, 0);
                    box(world, x, 8 + random.nextInt(3), z, x + 1, 13, z + 1, FULL);
                }
            }
            int gaps = 1 + random.nextInt(3);
            int size = 0;
            for (int gap = 0; gap < gaps; gap++) {
                int wide = 1 + random.nextInt(3);
                int high = 1 + random.nextInt(3);
                int at = 12 + random.nextInt(13);
                int side = random.nextInt(4);
                int from = side < 2 ? 8 : 28;
                if (side % 2 == 0) {
                    box(world, from, 13 - high, at, from + 4, 14, at + wide, 0);
                } else {
                    box(world, at, 13 - high, from, at + wide, 14, from + 4, 0);
                }
                size += wide * high;
            }
            wakeAll(world);
            rounds(world, random.nextInt(50));
            List<int[]> blocks = seal(world);
            long above = sum(world, 12, 8, 12, 28, 18, 28);
            wakeAll(world);
            world.untilCalm(flowRules, ENOUGH);
            long lost = above - sum(world, 12, 8, 12, 28, 18, 28);
            int again = seal(world).size();
            if (tooWide || blocks.size() > 2 * size || lost > (4 + 4 * size) * FULL || again > 0) {
                failures.add(
                    "shore " + attempt
                        + ": gap "
                        + size
                        + ", blocks "
                        + blocks.size()
                        + ", afterwards "
                        + lost
                        + " steps, again "
                        + again
                        + (tooWide ? ", too wide" : ""));
            }
        }
        assertEquals("", String.join("\n", failures));
    }

    /** Below the shore lies a narrow, deep trench. What stands in it has only run out and is no lake of its own. */
    @Test
    void noDamsInTheTrench() {
        List<String> failures = new ArrayList<>();
        int again = 0;
        for (int narrow = 1; narrow <= 4; narrow++) {
            for (int hole = 1; hole <= 3; hole++) {
                for (int elapsed = 0; elapsed <= 200; elapsed += 5) {
                    TestWorld world = new TestWorld(34, 16, 31, elapsed);
                    world.fill(0, 15, WALL);
                    world.fill(15, 16, 0);
                    box(world, 2, 10, 6, 20, 15, 24, FULL);
                    box(world, 24, 2, 2, 24 + narrow, 15, 29, 0);
                    box(world, 20, 13, 13, 24, 15, 13 + hole, 0);
                    wakeAll(world);
                    rounds(world, elapsed);
                    int blocks = seal(world).size();
                    rounds(world, elapsed % 20);
                    again += sealAgainAtOnce(world).isEmpty() ? 0 : 1;
                    rounds(world, SETTLED);
                    blocks = seal(world).size();
                    if (blocks > 0) {
                        failures.add(
                            "trench " + narrow + " wide, hole " + hole + ", after " + elapsed + " later: " + blocks);
                    }
                    if (blocks > 2 * hole) {
                        failures.add("trench " + narrow + " wide, hole " + hole + ", after " + elapsed + ": " + blocks);
                    }
                }
            }
        }
        assertEquals("", String.join("\n", failures));
        // 492 trenches, and the command comes once more at once, while everything is moving below
        assertTrue(again <= 5, "something was added the second time: " + again);
    }

    /** A lake with a leak above, another one with its own below. Only the second look recognizes the lower one. */
    @Test
    void twoLakesOnTopOfEachOther() {
        for (int elapsed = 0; elapsed <= 200; elapsed += 20) {
            TestWorld world = new TestWorld(30, 24, 30, elapsed);
            world.fill(0, 24, WALL);
            box(world, 2, 1, 2, 28, 5, 28, 0);
            box(world, 4, 8, 4, 26, 13, 26, FULL);
            box(world, 6, 13, 6, 24, 15, 24, 0);
            box(world, 6, 17, 6, 24, 21, 24, FULL);
            box(world, 2, 21, 2, 28, 24, 28, 0);
            box(world, 12, 15, 12, 14, 17, 14, 0);
            box(world, 18, 5, 18, 20, 8, 20, 0);
            wakeAll(world);
            rounds(world, elapsed);
            assertEquals(4, seal(world).size(), "above after " + elapsed);
            rounds(world, SETTLED);
            assertEquals(4, seal(world).size(), "below after " + elapsed);
            long inCave = sum(world, 2, 1, 2, 28, 5, 28);
            wakeAll(world);
            world.untilCalm(flowRules, ENOUGH);
            // What was still on the way in the shaft
            assertTrue(sum(world, 2, 1, 2, 28, 5, 28) - inCave <= 4 * 3 * FULL, "still draining after " + elapsed);
        }
    }

    /**
     * A cave with hollows and steps below the lake. What has run out spreads in it, from hollow to hollow. At the
     * second look hardly any of it may look like a leak.
     */
    @Test
    void noDamsInTheCave() {
        int withDam = 0;
        for (int seed = 0; seed < 60; seed++) {
            Random random = new Random(seed);
            TestWorld world = new TestWorld(50, 26, 50, seed);
            world.fill(0, 26, WALL);
            double a = random.nextDouble() * 6;
            double b = random.nextDouble() * 6;
            double c = 0.15 + random.nextDouble() * 0.4;
            for (int x = 1; x < 49; x++) {
                for (int z = 1; z < 49; z++) {
                    double ground = 6 + 3 * Math.sin(x * c + a)
                        + 2 * Math.cos(z * c * 1.3 + b)
                        + random.nextInt(2) * 0.6;
                    box(world, x, Math.max(1, (int) Math.round(ground)), z, x + 1, 13, z + 1, 0);
                }
            }
            box(world, 10, 15, 10, 40, 20, 40, FULL);
            box(world, 10, 20, 10, 40, 26, 40, 0);
            int x = 12 + random.nextInt(24);
            int z = 12 + random.nextInt(24);
            int wide = 1 + random.nextInt(3);
            box(world, x, 13, z, x + wide, 15, z + wide, 0);
            wakeAll(world);
            rounds(world, 20 + random.nextInt(200));
            assertEquals(wide * wide, seal(world).size(), "cave " + seed);
            rounds(world, SETTLED);
            int again = seal(world).size();
            assertTrue(again <= 20, "cave " + seed + ", second look: " + again);
            withDam += again > 0 ? 1 : 0;
        }
        assertTrue(withDam <= 10, "caves with a dam: " + withDam);
    }

    /**
     * A lake of 72 by 72 with a hole of up to 4 by 4 that was open for a long time: Around the hole it has sunk far and
     * is almost empty at the top. Only the hole itself closes, not a single block is added anywhere in the lake.
     */
    @Test
    void largeLakeOpenForLong() {
        for (int seed = 0; seed < 60; seed++) {
            Random random = new Random(seed);
            int deep = 2 + random.nextInt(6);
            TestWorld world = new TestWorld(84, 32, 84, seed);
            world.fill(0, 32, WALL);
            box(world, 2, 2, 2, 82, 12, 82, 0);
            box(world, 6, 16, 6, 78, 16 + deep, 78, FULL);
            box(world, 6, 16 + deep, 6, 78, 32, 78, 0);
            int x = 10 + random.nextInt(60);
            int z = 10 + random.nextInt(60);
            int wide = 1 + random.nextInt(4);
            box(world, x, 12, z, x + wide, 16, z + wide, 0);
            wakeAll(world);
            int elapsed = 20 + random.nextInt(380);
            rounds(world, elapsed);
            assertEquals(wide * wide, seal(world).size(), "lake " + seed + ", " + deep + " deep, after " + elapsed);
        }
    }

    /**
     * A big piece is missing in the middle of the lake, for instance because someone has taken something out. It simply
     * closes up.
     */
    @Test
    void largeDentStays() {
        for (int attempt = 0; attempt < 300; attempt++) {
            Random random = new Random(attempt);
            TestWorld world = lakeAboveCave(attempt);
            int x = 6 + random.nextInt(10);
            int y = 10 + random.nextInt(4);
            int z = 6 + random.nextInt(10);
            box(world, x, y, z, x + 1 + random.nextInt(6), y + 1 + random.nextInt(3), z + 1 + random.nextInt(6), 0);
            wakeAll(world);
            rounds(world, random.nextInt(10));
            assertEquals(0, seal(world).size(), "attempt " + attempt);
        }
    }
}
