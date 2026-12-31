package com.snellefiets.daycreatures.tree;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class StraightWayTest {

    private final DrawnWorld world = new DrawnWorld();

    @BeforeEach
    void oneLog() {
        world.fill(0, FEET, 0, 0, FEET + 4, 0, Kind.WOOD);
    }

    private boolean isFree(double fromX, double fromZ, double toX, double toZ) {
        return StraightWay.isFree(world, FEET, new double[] { fromX, fromZ }, new double[] { toX, toZ });
    }

    @Test
    void acrossOpenGround() {
        assertTrue(isFree(-1.5, -1.5, -1.5, 2.5));
    }

    @Test
    void notThroughALog() {
        assertFalse(isFree(-1.5, 0.5, 2.5, 0.5));
    }

    @Test
    void notThroughTheVeryEdgeOfALog() {
        // Crosses the corner at 1, 1 by three hundredths of a block
        assertFalse(isFree(-0.04, 2, 2, -0.04));
        assertFalse(isFree(0.05, 2, 2, 0.05), "it is not just a line");
        assertTrue(isFree(0.3, 2, 2, 0.3));
    }

    @Test
    void whereItStandsDoesNotMatter() {
        world.fill(-1, FEET, 5, -1, FEET, 5, Kind.SOLID);
        assertTrue(isFree(-0.9, 5.5, -0.9, 2.5), "on a slab, for example");
    }
}
