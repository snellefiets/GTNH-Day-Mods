package com.snellefiets.daycreatures.tree;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class WayOutTest {

    private final DrawnWorld world = new DrawnWorld();
    /** South of a trunk at 0, 0. */
    private final Lane south = new Lane(0, 1, 0, -1, FEET, FEET + 4);

    private void bush(int size) {
        world.fill(-size, FEET, -size, size, FEET + 1, size, Kind.LEAVES);
        world.fill(0, FEET, 0, 0, FEET + 4, 0, Kind.WOOD);
    }

    private int[] end() {
        List<int[]> way = WayOut.find(world, south);
        assertNotNull(way);
        for (int[] at : way) assertEquals(
            true,
            world.kind(at[0], FEET, at[1])
                .passable());
        return way.get(way.size() - 1);
    }

    @Test
    void nothingInTheWay() {
        assertEquals(
            1,
            WayOut.find(world, south)
                .size());
    }

    @Test
    void straightOutOfTheLowLeaves() {
        bush(2);
        assertArrayEquals(new int[] { 0, 3 }, end());
    }

    @Test
    void aroundTheNextTrunk() {
        bush(2);
        world.fill(0, FEET, 3, 0, FEET + 4, 3, Kind.WOOD);
        int[] end = end();
        assertEquals(3, Math.max(Math.abs(end[0]), Math.abs(end[1])));
    }

    @Test
    void noWayOut() {
        bush(8);
        assertNull(WayOut.find(world, south));
    }
}
