package com.snellefiets.daycreatures.tree;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.bird.BirdKind;
import com.snellefiets.daycreatures.bird.FlightPath;
import com.snellefiets.daycreatures.bird.FlightPlanner;
import com.snellefiets.daycreatures.place.Pit;
import com.snellefiets.daycreatures.place.Room;
import com.snellefiets.daycreatures.place.Shelter;

/** In a superflat world the grass is three blocks above the bottom, far below 0. Life goes on there as everywhere. */
class LowWorldTest {

    private static final int LOW_FEET = -60;
    private static final int DOWN = FEET - LOW_FEET;

    /** The same land, only that much deeper. */
    private record Lowered(BlockLook above) implements BlockLook {

        @Override
        public Kind kind(int x, int y, int z) {
            return y < BOTTOM ? Kind.UNKNOWN : above.kind(x, y + DOWN, z);
        }

        @Override
        public int top(int x, int z) {
            return above.top(x, z) - DOWN;
        }

        @Override
        public boolean loaded(int x, int z) {
            return above.loaded(x, z);
        }

        @Override
        public boolean isGrass(int x, int y, int z) {
            return above.isGrass(x, y + DOWN, z);
        }
    }

    private final DrawnWorld high = new DrawnWorld().oak(10, 10, 5);
    private final BlockLook low = new Lowered(high);

    @Test
    void theGroundIsFound() {
        assertEquals(LOW_FEET, Shelter.surface(low, 0, 0));
        assertEquals(LOW_FEET, Shelter.surface(low, 10, 11));
    }

    @Test
    void aTreeIsATree() {
        Tree tree = TreeReader.under(low, 10, 11);
        assertNotNull(tree);
        assertEquals(TreeReader.under(high, 10, 11).y - DOWN, tree.y);
    }

    @Test
    void thereIsRoomToWalk() {
        Room room = new Room(low, (x, y, z) -> false, 3);
        assertEquals(6, room.free(new double[] { 0.5, LOW_FEET, 0.5 }, Math.PI, 6));
    }

    @Test
    void aHoleHasAWayOut() {
        high.fill(-7, FEET - 3, -7, -3, FEET - 1, -3, BlockLook.Kind.FREE);
        Pit.Exit exit = Pit.exit(low, -5, LOW_FEET - 3, -5);
        assertNotNull(exit);
        assertEquals(LOW_FEET, exit.top);
    }

    @Test
    void birdsStayCloseToTheGround() {
        double[] from = { 0.5, LOW_FEET, 0.5 };
        double[] to = { 5.5, LOW_FEET, 0.5 };
        FlightPath path = FlightPlanner.plan(low, BirdKind.ROBIN, from, to);
        assertNotNull(path);
        for (double at = 0; at < path.length(); at += 0.5) assertEquals(LOW_FEET, path.at(at)[1], 8);
    }
}
