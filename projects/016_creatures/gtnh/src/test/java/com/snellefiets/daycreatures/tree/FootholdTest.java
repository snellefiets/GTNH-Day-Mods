package com.snellefiets.daycreatures.tree;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class FootholdTest {

    private final DrawnWorld world = new DrawnWorld().oak(0, 0, 6);

    @Test
    void besideTheTrunkInTheCrownAndOnTheGround() {
        assertTrue(Foothold.isAt(world, 1, FEET + 2, 0));
        assertTrue(Foothold.isAt(world, 0, FEET + 2, -1));
        assertTrue(Foothold.isAt(world, 2, FEET + 4, 2));
        assertTrue(Foothold.isAt(world, 9, FEET, 9));
    }

    @Test
    void notInMidAir() {
        assertFalse(Foothold.isAt(world, 1, FEET + 2, 1));
        world.fill(-3, FEET, -3, 3, FEET + 8, 3, Kind.FREE);
        assertFalse(Foothold.isAt(world, 1, FEET + 2, 0), "the tree was felled");
    }
}
