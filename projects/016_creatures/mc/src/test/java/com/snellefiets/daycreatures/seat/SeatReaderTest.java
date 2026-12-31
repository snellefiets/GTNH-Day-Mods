package com.snellefiets.daycreatures.seat;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class SeatReaderTest {

    private static final double HALF = 0.15;

    private DrawnSeats world;

    @BeforeEach
    void meadow() {
        world = new DrawnSeats();
    }

    @Test
    void aFenceOnTheGroundIsASeat() {
        Seat seat = SeatReader.edge(world.build(3, FEET, 3, 1), 3, 3);
        assertEquals(Seat.Kind.BUILT, seat.kind);
        assertEquals(FEET + 1, seat.y);
        assertEquals(1, seat.drop);
    }

    @Test
    void theFeetAreOnTheVisibleTop() {
        assertEquals(FEET + 0.8125, SeatReader.edge(world.build(3, FEET, 3, 0.8125), 3, 3).y);
        assertEquals(FEET + 0.5, SeatReader.edge(world.build(6, FEET, 6, 0.5), 6, 6).y);
    }

    @Test
    void onlyTheEdgeOfARoof() {
        world.fill(0, FEET, 0, 8, FEET + 3, 8, Kind.SOLID);
        assertNull(SeatReader.edge(world, 4, 4));
        assertEquals(4, SeatReader.edge(world, 0, 4).drop);
    }

    @Test
    void aStepInAMeadowIsNone() {
        world.fill(0, FEET, 0, 8, FEET, 8, Kind.SOIL);
        assertNull(SeatReader.edge(world, 0, 4));
        world.fill(0, FEET + 1, 0, 8, FEET + 1, 8, Kind.SOIL);
        assertEquals(Seat.Kind.NATURAL, SeatReader.edge(world, 0, 4).kind);
    }

    @Test
    void notInTheMud() {
        world.fill(0, FEET - 1, 0, 8, FEET - 1, 8, Kind.SOFT);
        assertNull(SeatReader.ground(world, 4, 4));
        assertNull(SeatReader.anything(world, 4, 4));
    }

    @Test
    void notOnWhatHurtsNorOnWater() {
        assertNull(
            SeatReader.edge(
                world.build(3, FEET, 3, 1)
                    .hurting(3, FEET, 3),
                3,
                3));
        assertNull(SeatReader.anything(world, 3, 3));
        world.fill(5, FEET, 5, 9, FEET + 2, 9, Kind.LIQUID);
        assertNull(SeatReader.edge(world, 5, 5));
        assertNull(SeatReader.anything(world, 7, 7));
    }

    @Test
    void onlyTheHighestBlockCounts() {
        world.build(3, FEET, 3, 1);
        world.set(3, FEET + 4, 3, Kind.SOLID);
        assertEquals(FEET + 5, SeatReader.edge(world, 3, 3).y);
    }

    @Test
    void theGroundHasToBeFlatAndBare() {
        assertEquals(Seat.Kind.GROUND, SeatReader.ground(world, 0, 0).kind);
        assertNull(SeatReader.ground(world.plant(0, FEET, 0), 0, 0));
        world.build(5, FEET, 5, 1);
        assertNull(SeatReader.ground(world, 4, 5));
        assertNull(SeatReader.ground(world, 5, 5));
    }

    @Test
    void hopsOnlyOverLevelGround() {
        Seat seat = SeatReader.ground(world, 0, 0);
        assertTrue(SeatReader.isLevel(world, seat, new double[] { 0.8, 0.5 }, HALF));
        world.build(1, FEET, 0, 1);
        assertTrue(SeatReader.isLevel(world, seat, new double[] { 0.8, 0.5 }, HALF));
        assertFalse(SeatReader.isLevel(world, seat, new double[] { 0.9, 0.5 }, HALF));
        world.set(-1, FEET - 1, 0, Kind.LIQUID);
        assertFalse(SeatReader.isLevel(world, seat, new double[] { 0.1, 0.5 }, HALF));
    }

    @Test
    void sleepsInTheLeavesNotOnTop() {
        world.oak(0, 0, 5);
        Seat bed = SeatReader.crown(world, 1, 0);
        assertEquals(Kind.LEAVES, world.kind(1, (int) bed.y, 0));
        assertEquals(Kind.LEAVES, world.kind(1, (int) bed.y + 1, 0));
        assertNull(SeatReader.crown(world, 6, 0));
    }

    @Test
    void noticesThatItIsGone() {
        Seat fence = SeatReader.edge(world.build(3, FEET, 3, 1), 3, 3);
        assertTrue(SeatReader.holds(world, fence));
        world.set(3, FEET, 3, Kind.FREE);
        assertFalse(SeatReader.holds(world, fence));
        assertNotNull(SeatReader.anything(world, 3, 3));
    }

    @Test
    void nothingWhereNothingIsLoaded() {
        world.unloaded = true;
        assertNull(SeatReader.edge(world, 0, 0));
        assertNull(SeatReader.ground(world, 0, 0));
        assertNull(SeatReader.crown(world, 0, 0));
    }
}
