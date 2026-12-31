package com.snellefiets.daycreatures.place;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class PitTest {

    private static final int FEET = DrawnWorld.FEET;

    /** Eight by six blocks, like the one three squirrels were caught in. */
    private static DrawnWorld pit(int deep) {
        DrawnWorld world = new DrawnWorld();
        world.fill(0, FEET - deep, 0, 7, FEET - 1, 5, Kind.FREE);
        return world;
    }

    @Test
    void aMeadowIsNoPit() {
        assertFalse(Pit.isTrap(new DrawnWorld(), 0, FEET, 0));
        assertNull(Pit.exit(new DrawnWorld(), 0, FEET, 0));
    }

    @Test
    void oneBlockDownIsNoPitButTwoAre() {
        assertFalse(Pit.isTrap(pit(1), 3, FEET - 1, 3));
        assertTrue(Pit.isTrap(pit(2), 3, FEET - 2, 3));
        assertTrue(Pit.isTrap(pit(3), 3, FEET - 3, 3));
    }

    @Test
    void stairsLeadOut() {
        DrawnWorld world = pit(3);
        world.fill(0, FEET - 3, 0, 0, FEET - 2, 0, Kind.SOIL);
        world.set(1, FEET - 3, 0, Kind.SOIL);
        assertFalse(Pit.isTrap(world, 5, FEET - 3, 4));
    }

    @Test
    void theClosestWallLeadsOut() {
        Pit.Exit exit = Pit.exit(pit(3), 6, FEET - 3, 3);
        assertNotNull(exit);
        assertEquals(1, exit.toWallX);
        assertEquals(0, exit.toWallZ);
        assertEquals(FEET, exit.top);
        assertEquals(7, exit.way.get(exit.way.size() - 1)[0]);
        assertEquals(6, exit.way.get(0)[0]);
    }

    @Test
    void notUpAPillarInTheMiddle() {
        DrawnWorld world = pit(5);
        world.fill(3, FEET - 5, 3, 3, FEET - 4, 3, Kind.SOLID);
        Pit.Exit exit = Pit.exit(world, 2, FEET - 5, 3);
        assertNotNull(exit);
        assertEquals(FEET, exit.top);
    }

    @Test
    void aWallThatIsTooHighOrCoveredIsNoWayOut() {
        assertNotNull(Pit.exit(pit(8), 3, FEET - 8, 3));
        assertNull(Pit.exit(pit(9), 3, FEET - 9, 3));
        DrawnWorld roofed = pit(3);
        roofed.fill(-1, FEET, -1, 8, FEET, 6, Kind.SOLID);
        assertNull(Pit.exit(roofed, 3, FEET - 3, 3));
    }

    @Test
    void waterAroundAnIslandCannotBeClimbed() {
        DrawnWorld world = new DrawnWorld();
        world.fill(-12, FEET - 1, -12, 12, FEET - 1, 12, Kind.LIQUID);
        world.fill(-2, FEET - 1, -2, 2, FEET - 1, 2, Kind.SOIL);
        assertNull(Pit.exit(world, 0, FEET, 0));
    }

    @Test
    void whoSwimsAtTheBottomGetsOutToo() {
        DrawnWorld world = pit(3);
        world.fill(0, FEET - 5, 0, 7, FEET - 4, 5, Kind.LIQUID);
        // From the bottom of the water as well as from its surface
        for (int feet = FEET - 5; feet <= FEET - 3; feet++) {
            Pit.Exit exit = Pit.exit(world, 5, feet, 3);
            assertNotNull(exit, "from " + feet);
            assertEquals(FEET, exit.top);
            assertEquals(FEET - 3, exit.way.get(0)[1], "it swims at the surface");
        }
    }

    @Test
    void aPondInAMeadowIsNoPit() {
        DrawnWorld world = new DrawnWorld();
        world.fill(0, FEET - 2, 0, 5, FEET - 1, 5, Kind.LIQUID);
        assertNull(Pit.exit(world, 3, FEET - 1, 3));
    }

    @Test
    void whereNothingIsLoadedThereMayBeAWayOut() {
        DrawnWorld world = pit(3);
        world.fill(8, FEET - 4, 0, 8, FEET - 1, 5, Kind.UNKNOWN);
        world.unloaded = true;
        assertFalse(Pit.isTrap(world, 3, FEET - 3, 3));
    }
}
