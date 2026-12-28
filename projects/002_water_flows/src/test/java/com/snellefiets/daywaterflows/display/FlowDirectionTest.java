package com.snellefiets.daywaterflows.display;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.Sides;

/** Every case in which water pushes or does not. The block itself is at 0, 5, 0, everything else around it is solid. */
class FlowDirectionTest {

    private static final int Y = 5;
    private static final int WALL = IRuleWorld.WALL;

    private final Map<String, Integer> world = new HashMap<>();

    private FlowDirectionTest set(int x, int y, int z, int level) {
        world.put(x + " " + y + " " + z, level);
        return this;
    }

    private String direction() {
        int[] r = FlowDirection.direction((x, y, z) -> world.getOrDefault(x + " " + y + " " + z, WALL), 0, Y, 0, 2);
        return r[0] + " " + r[1];
    }

    /** The same applies on each of the four sides. */
    private void onEverySide(int force, int here, int beside, int below) {
        for (int side = 0; side < Sides.COUNT; side++) {
            int dx = Sides.DX[side];
            int dz = Sides.DZ[side];
            world.clear();
            set(0, Y, 0, here).set(dx, Y, dz, beside)
                .set(dx, Y - 1, dz, below);
            assertEquals(dx * force + " " + dz * force, direction(), here + " beside " + beside + " above " + below);
        }
    }

    @Test
    void standsStillWithOneStepDifferenceAtMost() {
        for (int here = 1; here <= 8; here++) {
            for (int there = Math.max(1, here - 1); there <= Math.min(8, here + 1); there++) {
                onEverySide(0, here, there, WALL);
                onEverySide(0, here, there, 0);
            }
        }
    }

    @Test
    void fromTwoStepsOnToTheLowerOne() {
        onEverySide(2, 5, 3, WALL);
        onEverySide(7, 8, 1, 8);
        // If it is higher beside it, it comes from there
        onEverySide(-2, 3, 5, WALL);
        onEverySide(-7, 1, 8, 0);
    }

    @Test
    void atAnEdgeEvenTheLastStepFalls() {
        onEverySide(8 + 8, 8, 0, 0);
        onEverySide(8 + 1, 8, 0, 7);
        onEverySide(1 + 8, 1, 0, 0);
        onEverySide(1 + 5, 1, 0, 3);
    }

    @Test
    void intoTheOpenOnSolidGround() {
        for (int below : new int[] { WALL, 8 }) {
            for (int here = 2; here <= 8; here++) {
                onEverySide(here, here, 0, below);
            }
            // The last step stays where it is
            onEverySide(0, 1, 0, below);
        }
    }

    @Test
    void standsStillAtAWall() {
        for (int here = 1; here <= 8; here++) {
            onEverySide(0, here, WALL, 0);
        }
    }

    /** All four sides are added up. */
    @Test
    void severalSides() {
        set(0, Y, 0, 5).set(1, Y, 0, 2)
            .set(-1, Y, 0, 8)
            .set(0, Y, 1, 4)
            .set(0, Y, -1, 0);
        assertEquals("6 -5", direction());
        // Equally strong to both sides means: it stands still
        world.clear();
        set(0, Y, 0, 8).set(1, Y, 0, 3)
            .set(-1, Y, 0, 3);
        assertEquals("0 0", direction());
    }
}
