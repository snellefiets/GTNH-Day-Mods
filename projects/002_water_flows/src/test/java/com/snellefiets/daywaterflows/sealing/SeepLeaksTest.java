package com.snellefiets.daywaterflows.sealing;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static com.snellefiets.daywaterflows.flow.IRuleWorld.WALL;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.flow.FlowRules;
import com.snellefiets.daywaterflows.flow.SeepRules;
import com.snellefiets.daywaterflows.flow.TestWorld;

/** Lakes that seep away through blocks with gaps, and what closes them. */
class SeepLeaksTest {

    private static final int DISTANCE = 8;
    private static final int TICKS_PER_STEP = 20;
    private static final int Z = 10;
    /** The lake reaches up to here, then comes the shore. */
    private static final int SHORE = 15;

    private final FlowRules flowRules = new FlowRules(2, 4, 8);
    private final SeepRules seepRules = new SeepRules(flowRules, 2, DISTANCE, () -> TICKS_PER_STEP);
    private final LeakRules leakRules = new LeakRules(DISTANCE);
    private int tooWide;

    /** A lake 14 x 3 x 18 at height 4, behind a shore one block thick everything is open and deeper. */
    private TestWorld lake() {
        TestWorld world = new TestWorld(40, 9, 20);
        world.seepWith(seepRules);
        world.fill(0, 7, WALL);
        for (int z = 1; z < 19; z++) {
            for (int y = 2; y < 7; y++) {
                for (int x = SHORE + 1; x < 39; x++) {
                    world.set(x, y, z, 0);
                }
            }
            for (int y = 4; y < 7; y++) {
                for (int x = 1; x < SHORE; x++) {
                    world.set(x, y, z, FULL);
                }
            }
        }
        return world;
    }

    /** One pass over everything that can move, like the command. */
    private List<int[]> seal(TestWorld world) {
        List<int[]> placed = new ArrayList<>();
        tooWide = 0;
        leakRules.forgetSpill();
        leakRules.begin();
        for (int y = world.height - 1; y >= 0; y--) {
            for (int z = 0; z < world.depth; z++) {
                for (int x = 0; x < world.width; x++) {
                    while ((flowRules.canFlow(world, x, y, z) || seepRules.canSeep(world, x, y, z))
                        && close(world, x, y, z, placed)) {
                        // Maybe there is more than one leak here
                    }
                }
            }
        }
        return placed;
    }

    private boolean close(TestWorld world, int x, int y, int z, List<int[]> placed) {
        int needed = leakRules.search(world, x, y, z);
        tooWide += needed == LeakRules.TOO_WIDE ? 1 : 0;
        for (int i = 0; i < needed; i++) {
            int[] pos = { leakRules.x(i), leakRules.y(i), leakRules.z(i) };
            assertTrue(world.level(pos[0], pos[1], pos[2]) != WALL, "never replaces a block");
            world.set(pos[0], pos[1], pos[2], WALL);
            placed.add(pos);
        }
        return needed > 0;
    }

    private static void wakeAll(TestWorld world) {
        for (int y = 0; y < world.height; y++) {
            for (int z = 0; z < world.depth; z++) {
                for (int x = 0; x < world.width; x++) {
                    world.wake(x, y, z);
                }
            }
        }
    }

    private static long inLake(TestWorld world) {
        long sum = 0;
        for (int y = 4; y < world.height; y++) {
            for (int z = 0; z < world.depth; z++) {
                for (int x = 0; x < SHORE; x++) {
                    sum += Math.max(0, world.level(x, y, z));
                }
            }
        }
        return sum;
    }

    /** No matter how long it has been seeping: The block goes behind the pipe, and afterwards nothing is lost. */
    @Test
    void behindAPipeInTheShore() {
        for (int rounds = 0; rounds <= 200; rounds += 40) {
            TestWorld world = lake();
            world.setLeaky(SHORE, 5, Z);
            wakeAll(world);
            world.untilCalm(flowRules, rounds);
            List<int[]> placed = seal(world);
            assertEquals(1, placed.size(), "after " + rounds);
            assertArrayEquals(new int[] { SHORE + 1, 5, Z }, placed.get(0));
            assertEquals(WALL, world.level(SHORE, 5, Z));
            long before = inLake(world);
            wakeAll(world);
            world.untilCalm(flowRules, 1000);
            assertEquals(before, inLake(world));
            assertEquals(0, seal(world).size());
            assertEquals(0, tooWide);
        }
    }

    /** A rail at the bottom of a narrow pit in the bed, beside a cave. */
    @Test
    void aPitInTheBedBelongsToTheLake() {
        TestWorld world = lake();
        world.set(6, 3, Z, FULL);
        world.setLeaky(6, 2, Z);
        world.set(5, 2, Z, 0);
        world.set(5, 1, Z, 0);
        List<int[]> placed = seal(world);

        assertEquals(1, placed.size());
        assertArrayEquals(new int[] { 5, 2, Z }, placed.get(0));
    }

    /** Two pipes stand out: one spot at each of their sides, one below each and one in front. */
    @Test
    void aShortEndIsWalledIn() {
        TestWorld world = lake();
        for (int x = SHORE; x <= SHORE + 2; x++) {
            world.setLeaky(x, 5, Z);
        }
        assertEquals(7, seal(world).size());
        assertEquals(0, tooWide);
        assertEquals(0, seal(world).size());
    }

    /** A pipe through half the lake that goes on outside stays as it is. It is one leak, not one per block of water. */
    @Test
    void aLongPipeStaysAndIsReportedOnce() {
        TestWorld world = lake();
        for (int x = SHORE - 6; x < SHORE + 15; x++) {
            world.setLeaky(x, 5, Z);
        }
        assertEquals(0, seal(world).size());
        assertEquals(1, tooWide);
    }

    /** On both sides of the fence there is lake, the right half only stands lower. */
    @Test
    void aFenceAcrossALakeGetsNoDam() {
        TestWorld world = new TestWorld(20, 6, 8);
        world.seepWith(seepRules);
        world.fill(0, 5, WALL);
        for (int z = 1; z < 7; z++) {
            for (int x = 1; x < 19; x++) {
                world.set(x, 2, z, FULL);
                world.set(x, 3, z, x < 10 ? FULL : 6);
            }
            world.setLeaky(10, 2, z);
            world.setLeaky(10, 3, z);
        }
        assertTrue(seepRules.canSeep(world, 9, 3, 3));
        assertEquals(0, seal(world).size());
        assertEquals(0, tooWide);
    }

    /** Whoever fills a small tub beside a fence keeps the fence as it is. */
    @Test
    void aPuddleIsNoLake() {
        TestWorld world = new TestWorld(12, 5, 6);
        world.seepWith(seepRules);
        world.fill(0, 5, WALL);
        world.set(3, 2, 3, FULL);
        world.set(4, 2, 3, FULL);
        world.setLeaky(5, 2, 3);
        world.set(6, 2, 3, 0);
        assertTrue(seepRules.canSeep(world, 4, 2, 3));
        assertEquals(0, seal(world).size());
    }
}
