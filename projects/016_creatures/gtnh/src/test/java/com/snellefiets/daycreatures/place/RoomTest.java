package com.snellefiets.daycreatures.place;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

/** Where one can run, and where one can only leap. */
class RoomTest {

    private static final int Y = DrawnWorld.FEET;
    private static final double[] FEET = { 0.5, Y, 0.5 };
    private static final double EAST = 0;
    private static final double SOUTH = Math.PI / 2;
    private static final int FAR = 20;

    private final DrawnWorld world = new DrawnWorld();
    /** A fence looks like a solid block, but nobody gets onto it. */
    private int fenceX = Integer.MIN_VALUE;
    private final Room room = new Room(world, (x, y, z) -> x == fenceX && y == Y, 1);

    private void fence(int x) {
        fenceX = x;
        world.fill(x, Y, -30, x, Y, 30, Kind.SOLID);
    }

    @Test
    void aMeadowHasNoEnd() {
        assertEquals(FAR, room.free(FEET, EAST, FAR));
    }

    @Test
    void oneStepUpIsNothing() {
        world.fill(3, Y, -30, 30, Y, 30, Kind.SOIL);
        assertEquals(FAR, room.free(FEET, EAST, FAR));
    }

    @Test
    void aWallIsTheEnd() {
        world.fill(5, Y, -30, 5, Y + 1, 30, Kind.SOLID);
        assertEquals(4, room.free(FEET, EAST, FAR));
    }

    @Test
    void aFenceIsTheEndAlthoughItIsLow() {
        fence(5);
        assertEquals(4, room.free(FEET, EAST, FAR));
    }

    @Test
    void waterIsTheEnd() {
        world.fill(5, Y - 1, -30, 6, Y - 1, 30, Kind.LIQUID);
        assertEquals(4, room.free(FEET, EAST, FAR));
    }

    @Test
    void itRunsStraightAwayIfNothingIsInTheWay() {
        assertEquals(EAST, room.widest(FEET, EAST, FAR), 1e-9);
    }

    @Test
    void itTurnsWhereThereIsMoreRoom() {
        world.fill(3, Y, -30, 3, Y + 1, 30, Kind.SOLID);
        double angle = room.widest(FEET, EAST, FAR);
        assertTrue(Math.abs(Math.sin(angle)) > 0.9, "along the wall, not " + angle);
        assertEquals(FAR, room.free(FEET, angle, FAR));
    }

    @Test
    void nothingChangesItsWishIfTheWayIsOpen() {
        assertEquals(0.5, room.around(FEET, 0.5, EAST, FAR), 1e-9);
    }

    /** Leg by leg, as an animal does that runs from somebody who stands still. */
    @Test
    void itRunsAlongAFenceUntilItIsFarAway() {
        fence(6);
        double[] feet = FEET.clone();
        double[] danger = { -5.5, 0.5 };
        double before = 6;
        for (int leg = 0; leg < 5; leg++) {
            double away = Math.atan2(feet[2] - danger[1], feet[0] - danger[0]);
            double angle = room.around(feet, away, away, 6);
            int blocks = room.free(feet, angle, 6);
            feet[0] += Math.cos(angle) * blocks;
            feet[2] += Math.sin(angle) * blocks;
            double now = Math.hypot(feet[0] - danger[0], feet[2] - danger[1]);
            assertTrue(now >= before, "closer again: " + now + " after " + before);
            before = now;
        }
        assertTrue(before > 15, "only " + before);
    }

    /** Right behind it the leap would be too flat. */
    @Test
    void itLeapsOverAFence() {
        fence(2);
        assertArrayEquals(new double[] { 4.5, Y, 0.5 }, new Landing(world, FEET, 1).beyond(room, EAST, 6));
    }

    @Test
    void itLeapsOverADitch() {
        world.fill(2, Y - 1, -30, 3, Y - 1, 30, Kind.LIQUID);
        assertArrayEquals(new double[] { 4.5, Y, 0.5 }, new Landing(world, FEET, 1).beyond(room, EAST, 6));
    }

    @Test
    void aWideLakeIsTooMuch() {
        world.fill(2, Y - 1, -30, 12, Y - 1, 30, Kind.LIQUID);
        assertNull(new Landing(world, FEET, 1).beyond(room, EAST, Landing.FURTHEST));
    }

    @Test
    void aHighWallIsTooMuch() {
        world.fill(2, Y, -30, 2, Y + 4, 30, Kind.SOLID);
        assertNull(new Landing(world, FEET, 1).beyond(room, EAST, 6));
    }

    @Test
    void withoutAnythingInTheWayItLeapsAsFarAsItMay() {
        assertArrayEquals(new double[] { 0.5, Y, 5.5 }, new Landing(world, FEET, 1).beyond(room, SOUTH, 5));
    }

    private void hole(int deep) {
        world.fill(3, Y - deep, -30, 12, Y - 1, 30, Kind.FREE);
    }

    @Test
    void aHoleIsTheEndButOneStepDownIsNot() {
        hole(1);
        assertEquals(10, room.free(FEET, EAST, 10));
        assertFalse(room.hasDrop(FEET, EAST, 10));
        hole(2);
        assertEquals(2, room.free(FEET, EAST, 10));
        assertTrue(room.hasDrop(FEET, EAST, 10));
        assertFalse(room.hasDrop(FEET, EAST, 2), "not that far");
    }

    @Test
    void stairsAreNoDrop() {
        for (int i = 0; i < 3; i++) world.fill(3 + i, Y - 1 - i, -30, 12, Y - 1 - i, 30, Kind.FREE);
        assertFalse(room.hasDrop(FEET, EAST, 10));
    }

    @Test
    void neitherAWallNorWaterIsADrop() {
        world.fill(3, Y - 1, -30, 5, Y - 1, 30, Kind.LIQUID);
        assertFalse(room.hasDrop(FEET, EAST, 10));
        world.fill(2, Y, -30, 2, Y + 2, 30, Kind.SOLID);
        assertFalse(room.hasDrop(FEET, EAST, 10));
    }

    @Test
    void itDoesNotLandInAHole() {
        hole(2);
        assertNull(new Landing(world, FEET, 1).at(5.5, 0.5));
        assertArrayEquals(new double[] { 5.5, Y - 2, 0.5 }, new Landing(world, FEET, 3).at(5.5, 0.5));
    }
}
