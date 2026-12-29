package com.snellefiets.daywaterflows.flow;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.WALL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

/** Where does water come out behind blocks with gaps? Everything else in here is a wall. */
class SeepSearchTest {

    private static final int EAST = 1;
    private static final int DISTANCE = 8;
    private static final int MOST = 64;

    private final SeepSearch search = new SeepSearch(DISTANCE);
    private final TestWorld world = new TestWorld(24, 9, 24);

    SeepSearchTest() {
        world.fill(0, world.height, WALL);
    }

    /** All spots behind the block, in the order in which they are found. Walls count too. */
    private List<String> exits(int x, int y, int z) {
        List<String> exits = new ArrayList<>();
        search.follow(world, x, y, z, 0, (toX, toY, toZ) -> {
            exits.add(toX + "," + toY + "," + toZ);
            return false;
        });
        return exits;
    }

    @Test
    void belowComesFirstAndAboveNever() {
        world.setLeaky(5, 5, 5);
        assertEquals(Arrays.asList("5,4,5", "4,5,5", "6,5,5", "5,5,4", "5,5,6"), exits(5, 5, 5));
    }

    @Test
    void aCoverClosesOnlyItsSide() {
        world.setLeaky(5, 5, 5);
        world.cover(5, 5, 5, EAST);
        assertFalse(exits(5, 5, 5).contains("6,5,5"));
        assertEquals(4, exits(5, 5, 5).size());
        assertFalse(SeepSearch.isEntry(world, 6, 5, 5, Sides.opposite(EAST)));
        assertTrue(SeepSearch.isEntry(world, 4, 5, 5, EAST));
    }

    /** The cover may also sit on the next pipe. */
    @Test
    void aCoverStopsTheWayFromBothSides() {
        world.setLeaky(5, 5, 5);
        world.setLeaky(6, 5, 5);
        world.cover(6, 5, 5, Sides.opposite(EAST));
        assertTrue(exits(5, 5, 5).contains("6,5,5"), "it ends there like at a wall");
        assertFalse(exits(5, 5, 5).contains("7,5,5"));
    }

    @Test
    void itGetsExactlyAsFarAsSet() {
        for (int x = 2; x < 2 + DISTANCE; x++) {
            world.setLeaky(x, 5, 5);
        }
        String behind = 2 + DISTANCE + ",5,5";
        assertTrue(exits(2, 5, 5).contains(behind));
        world.setLeaky(1, 5, 5);
        assertFalse(exits(1, 5, 5).contains(behind));
    }

    /** It also finds its way around corners and down. */
    @Test
    void aBentPipeLeadsOn() {
        world.setLeaky(5, 5, 5);
        world.setLeaky(5, 4, 5);
        world.setLeaky(5, 4, 6);
        assertTrue(exits(5, 5, 5).contains("5,4,7"));
        assertFalse(exits(5, 4, 6).contains("5,6,5"));
    }

    /** Nobody looks through a whole hall of scaffolding. */
    @Test
    void aBigHeapIsNotSearchedCompletely() {
        for (int x = 1; x < 23; x++) {
            for (int z = 1; z < 23; z++) {
                world.setLeaky(x, 5, z);
            }
        }
        assertTrue(Collections.frequency(exits(12, 5, 12), "12,4,12") == 1);
        long below = exits(12, 5, 12).stream()
            .filter(pos -> pos.contains(",4,"))
            .count();
        assertEquals(MOST, below);
    }

    @Test
    void itStopsAsSoonAsSomebodyHasEnough() {
        world.setLeaky(5, 5, 5);
        int[] calls = new int[1];
        assertTrue(search.follow(world, 5, 5, 5, 0, (x, y, z) -> ++calls[0] == 2));
        assertEquals(2, calls[0]);
    }
}
