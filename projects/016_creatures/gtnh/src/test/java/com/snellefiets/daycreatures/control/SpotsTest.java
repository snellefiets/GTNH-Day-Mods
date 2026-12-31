package com.snellefiets.daycreatures.control;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class SpotsTest {

    private final DrawnWorld world = new DrawnWorld();

    private int ground(int x, int z) {
        return Spots.ground(world, x, z);
    }

    @Test
    void onTheMeadowAndBesideATrunk() {
        world.oak(0, 0, 5);
        assertEquals(FEET, ground(9, 9));
        assertEquals(FEET, ground(1, 0), "below the leaves");
    }

    @Test
    void neverInABlock() {
        world.oak(0, 0, 5);
        world.set(5, FEET, 0, Kind.LEAVES);
        world.set(6, FEET + 1, 0, Kind.LEAVES);
        assertEquals(BlockLook.NOWHERE, ground(0, 0), "in the trunk");
        assertEquals(BlockLook.NOWHERE, ground(5, 0), "in a bush");
        assertEquals(BlockLook.NOWHERE, ground(6, 0), "no room for its head");
    }

    @Test
    void notInTheWater() {
        world.lake(0, 0, 4, 4, 2);
        assertEquals(BlockLook.NOWHERE, ground(2, 2));
    }
}
