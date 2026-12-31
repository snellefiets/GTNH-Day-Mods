package com.snellefiets.daycreatures.swim;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static com.snellefiets.daycreatures.DrawnWorld.SOURCE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.place.Waters;
import com.snellefiets.daycreatures.swim.Crossing.Kind;
import com.snellefiets.daycreatures.swim.Crossing.Stage;
import com.snellefiets.daycreatures.tree.BlockLook;

class CrossingTest {

    private static final double SURFACE = FEET - 1 + SOURCE;
    private static final double CLOSE = 1;
    private static final int LONG = 40;

    private DrawnWorld world = new DrawnWorld();
    private double[] at;
    private boolean swims;
    private int swimsTaken;

    /** Does it get there? It is wherever each stage takes it. */
    private boolean arrives(double[] from, double[] goal) {
        Crossing crossing = new Crossing(world, new Waters(world));
        at = new double[] { from[0], FEET, from[1] };
        swims = false;
        swimsTaken = 0;
        while (distance(goal) > CLOSE) {
            if (crossing.givesUp(distance(goal))) return false;
            follow(swims ? crossing.inWater(at, goal) : crossing.onLand(at, goal));
        }
        return true;
    }

    private double distance(double[] goal) {
        return Math.hypot(at[0] - goal[0], at[2] - goal[1]);
    }

    private void follow(Stage stage) {
        if (stage.kind == Kind.STUCK) return;
        if (stage.kind == Kind.ENTER) swimsTaken++;
        swims = stage.kind == Kind.ENTER || stage.kind == Kind.SWIM;
        boolean isFlat = stage.to.length == 2;
        double height = swims ? SURFACE : FEET;
        at = isFlat ? new double[] { stage.to[0], height, stage.to[1] } : stage.to;
    }

    @Test
    void overChannelsToAllFourSides() {
        for (int wide = 1; wide <= 3; wide++) {
            DrawnWorld alongX = new DrawnWorld().lake(-LONG, 0, LONG, wide - 1, 2);
            DrawnWorld alongZ = new DrawnWorld().lake(0, -LONG, wide - 1, LONG, 2);
            for (double aside = 0; aside <= 9; aside += 1.5) {
                crossesOnce(alongX, new double[] { 0.5, -4.5 }, new double[] { aside, 8.5 });
                crossesOnce(alongX, new double[] { 0.5, 8.5 }, new double[] { aside, -4.5 });
                crossesOnce(alongZ, new double[] { -4.5, 0.5 }, new double[] { 8.5, aside });
                crossesOnce(alongZ, new double[] { 8.5, 0.5 }, new double[] { -4.5, aside });
            }
        }
    }

    private static void crossesOnce(DrawnWorld country, double[] from, double[] goal) {
        CrossingTest otter = new CrossingTest();
        otter.world = country;
        assertTrue(otter.arrives(from, goal), "to " + goal[0] + " " + goal[1]);
        assertEquals(1, otter.swimsTaken, "to " + goal[0] + " " + goal[1]);
    }

    @Test
    void aDitchAlongItsWay() {
        world.lake(0, 0, 20, 0, 2);
        assertTrue(arrives(new double[] { -3, 0.5 }, new double[] { 25, 0.5 }));
        assertTrue(arrives(new double[] { -3, 0.5 }, new double[] { 25, 3.5 }));
        assertTrue(arrives(new double[] { 10, -2.5 }, new double[] { 14, 2.5 }));
    }

    @Test
    void overALakeAndIntoAPond() {
        world.lake(0, -9, 18, 9, 3);
        assertTrue(arrives(new double[] { -6, 0 }, new double[] { 26, 5 }));
        assertTrue(arrives(new double[] { -6, 0 }, new double[] { 12, 0 }));
        assertTrue(swims);
    }

    @Test
    void waterFarAboveOrBelowIsNotOnTheWay() {
        for (int height : new int[] { -4, 4 }) {
            DrawnWorld cliff = new DrawnWorld();
            cliff.fill(3, FEET, -5, 20, FEET + 5, 5, BlockLook.Kind.FREE);
            if (height > 0) cliff.fill(3, FEET, -5, 20, FEET + height - 1, 5, BlockLook.Kind.SOIL);
            if (height < 0) cliff.fill(3, FEET + height, -5, 20, FEET - 1, 5, BlockLook.Kind.FREE);
            for (int x = 5; x <= 9; x++) for (int down = 1; down <= 2; down++) {
                cliff.pour(x, FEET + height - down, 0, SOURCE);
            }
            assertEquals(Kind.WALK, firstStage(cliff).kind, "at " + height);
        }
    }

    private static Stage firstStage(DrawnWorld country) {
        return new Crossing(country, new Waters(country))
            .onLand(new double[] { 0.5, FEET, 0.5 }, new double[] { 15.5, 0.5 });
    }

    /** Up a slope it goes as high as it gets, and there is a lake. */
    @Test
    void aLakeOnTopOfAHillIs() {
        DrawnWorld hill = new DrawnWorld();
        for (int x = 1; x <= 6; x++) hill.fill(x, FEET, -5, 20, FEET + x - 1, 5, BlockLook.Kind.SOIL);
        for (int x = 9; x <= 12; x++) for (int down = 1; down <= 2; down++) hill.pour(x, FEET + 6 - down, 0, SOURCE);
        assertEquals(Kind.ENTER, firstStage(hill).kind);
    }

    @Test
    void withoutABankItGivesUp() {
        world.lake(-LONG, -LONG, LONG, LONG, 3);
        Crossing crossing = new Crossing(world, new Waters(world));
        assertEquals(Kind.STUCK, crossing.inWater(new double[] { 0.5, SURFACE, 0.5 }, new double[] { 1.5, 0.5 }).kind);
        for (int i = 0; i < 5; i++) assertFalse(crossing.givesUp(1));
        assertTrue(crossing.givesUp(1));
    }
}
