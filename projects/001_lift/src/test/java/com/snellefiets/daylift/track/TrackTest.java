package com.snellefiets.daylift.track;

import static com.snellefiets.daylift.track.TrackKit.stopPoint;
import static net.minecraftforge.common.util.ForgeDirection.DOWN;
import static net.minecraftforge.common.util.ForgeDirection.EAST;
import static net.minecraftforge.common.util.ForgeDirection.NORTH;
import static net.minecraftforge.common.util.ForgeDirection.SOUTH;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static net.minecraftforge.common.util.ForgeDirection.WEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

class TrackTest {

    @Test
    void nothingThere() {
        assertNull(new TrackKit().trackAt(0, 0, 0));
    }

    /** It is the same track from every part, also with a side branch. */
    @Test
    void sideBranch() {
        TrackKit kit = new TrackKit().row(0, 0, 0, SOUTH, UP, 5)
            .junction(0, 5, 0, SOUTH)
            .row(0, 6, 0, SOUTH, UP, 4)
            .row(1, 5, 0, SOUTH, EAST, 3);
        assertEquals(13, kit.count());
        for (int[] pos : new int[][] { { 0, 0, 0 }, { 0, 5, 0 }, { 0, 9, 0 }, { 3, 5, 0 } }) {
            assertEquals(
                13,
                kit.trackAt(pos[0], pos[1], pos[2])
                    .length());
        }
    }

    @Test
    void loopCountsEachPartOnce() {
        TrackKit kit = loop();
        assertEquals(
            kit.count(),
            kit.trackAt(0, 0, 0)
                .length());
    }

    /** Four junctions and two rails between each of them in the floor. */
    private static TrackKit loop() {
        return new TrackKit().junction(0, 0, 0, UP)
            .row(1, 0, 0, UP, EAST, 2)
            .junction(3, 0, 0, UP)
            .row(3, 0, 1, UP, SOUTH, 2)
            .junction(3, 0, 3, UP)
            .row(1, 0, 3, UP, EAST, 2)
            .junction(0, 0, 3, UP)
            .row(0, 0, 1, UP, SOUTH, 2);
    }

    @Test
    void sideBySideDoesNotBelongTogether() {
        TrackKit kit = new TrackKit().row(0, 0, 0, SOUTH, UP, 6)
            .row(1, 0, 0, SOUTH, UP, 4)
            // Same spot, but another wall
            .row(0, 6, 0, NORTH, UP, 3);
        assertEquals(
            6,
            kit.trackAt(0, 0, 0)
                .length());
        assertEquals(
            4,
            kit.trackAt(1, 2, 0)
                .length());
    }

    @Test
    void gapSplits() {
        TrackKit kit = new TrackKit().row(0, 0, 0, UP, EAST, 9)
            .without(4, 0, 0);
        assertEquals(
            4,
            kit.trackAt(0, 0, 0)
                .length());
        assertEquals(
            4,
            kit.trackAt(8, 0, 0)
                .length());
    }

    /** More than 4096 parts are not searched. */
    @Test
    void searchEndsAtSomePoint() {
        assertEquals(
            Track.MAX_LENGTH,
            new TrackKit().row(0, 0, 0, UP, EAST, 5000)
                .trackAt(0, 0, 0)
                .length());
    }

    @Test
    void innerEdgeLeadsFromFloorToWall() {
        // The inner edge sits in the wall below the first wall rail and next to the last floor rail
        TrackKit kit = new TrackKit().row(0, 0, 1, UP, SOUTH, 3)
            .inner(0, 0, 0, UP, SOUTH)
            .row(0, 1, 0, SOUTH, UP, 3);
        Track track = kit.trackAt(0, 0, 3);
        assertEquals(7, track.length());
        assertEquals(stopPoint(0, 1, 0, SOUTH), track.neighbor(stopPoint(0, 0, 1, UP), NORTH));
        assertEquals(stopPoint(0, 0, 1, UP), track.neighbor(stopPoint(0, 1, 0, SOUTH), DOWN));
        // Both are the same block
        assertEquals(stopPoint(0, 0, 1, UP).inFront(), stopPoint(0, 1, 0, SOUTH).inFront());
        // It never stops on the inner edge itself
        assertFalse(track.has(stopPoint(0, 0, 0, UP)));
        assertFalse(track.has(stopPoint(0, 0, 0, SOUTH)));
    }

    @Test
    void outerEdgeLeadsOntoTheRoof() {
        TrackKit kit = new TrackKit().row(0, 0, 0, SOUTH, UP, 3)
            .outer(0, 3, 0, SOUTH, UP)
            .row(0, 3, -1, UP, NORTH, 2);
        Track track = kit.trackAt(0, 0, 0);
        assertEquals(6, track.length());
        assertEquals(stopPoint(0, 3, 0, SOUTH), track.neighbor(stopPoint(0, 2, 0, SOUTH), UP));
        assertEquals(stopPoint(0, 3, 0, UP), track.neighbor(stopPoint(0, 3, 0, SOUTH), UP));
        assertEquals(stopPoint(0, 3, -1, UP), track.neighbor(stopPoint(0, 3, 0, UP), NORTH));
        assertEquals(stopPoint(0, 3, 0, SOUTH), track.neighbor(stopPoint(0, 3, 0, UP), SOUTH));
        assertNull(track.neighbor(stopPoint(0, 3, -2, UP), NORTH));
    }

    /** At every wall corner, in both directions and back each time. */
    @Test
    void allWallCorners() {
        for (ForgeDirection a : new ForgeDirection[] { SOUTH, WEST, NORTH, EAST }) {
            for (ForgeDirection b : new ForgeDirection[] { a.getRotation(UP), a.getRotation(DOWN) }) {
                ForgeDirection fromA = b.getOpposite();
                TrackKit outer = new TrackKit().outer(0, 0, 0, a, b)
                    .rail(fromA.offsetX, 0, fromA.offsetZ, a, fromA)
                    .rail(-a.offsetX, 0, -a.offsetZ, b, a);
                Track track = outer.trackAt(0, 0, 0);
                assertEquals(3, track.length());
                StopPoint start = stopPoint(fromA.offsetX, 0, fromA.offsetZ, a);
                assertEquals(stopPoint(0, 0, 0, a), track.neighbor(start, b));
                assertEquals(stopPoint(0, 0, 0, b), track.neighbor(stopPoint(0, 0, 0, a), b));
                assertEquals(
                    stopPoint(-a.offsetX, 0, -a.offsetZ, b),
                    track.neighbor(stopPoint(0, 0, 0, b), a.getOpposite()));

                TrackKit inner = new TrackKit().inner(0, 0, 0, a, b)
                    .rail(b.offsetX, 0, b.offsetZ, a, b)
                    .rail(a.offsetX, 0, a.offsetZ, b, a);
                track = inner.trackAt(0, 0, 0);
                StopPoint onA = stopPoint(b.offsetX, 0, b.offsetZ, a);
                StopPoint onB = stopPoint(a.offsetX, 0, a.offsetZ, b);
                assertEquals(3, track.length());
                assertEquals(onB, track.neighbor(onA, b.getOpposite()));
                assertEquals(onA, track.neighbor(onB, a.getOpposite()));
                assertEquals(onA.inFront(), onB.inFront());
            }
        }
    }

    @Test
    void buttonsAndJunctions() {
        Track track = new TrackKit().button(0, 0, 0, UP, EAST)
            .rail(1, 0, 0, UP, EAST)
            .junction(2, 0, 0, UP)
            .button(3, 0, 0, UP, EAST)
            .trackAt(1, 0, 0);
        assertEquals(
            new HashSet<>(Arrays.asList(stopPoint(0, 0, 0, UP), stopPoint(3, 0, 0, UP))),
            new HashSet<>(track.buttons()));
        assertTrue(track.snaps(stopPoint(2, 0, 0, UP)));
        assertTrue(track.snaps(stopPoint(3, 0, 0, UP)));
        assertFalse(track.snaps(stopPoint(1, 0, 0, UP)));
        assertFalse(track.hasButton(stopPoint(2, 0, 0, UP)));
    }

    /** Two blocks in front of each rail, outside at the edge also diagonally in front. */
    @Test
    void whatHasToBeFreeInFrontOfTheRails() {
        assertEquals(
            new HashSet<>(
                Arrays.asList(
                    new BlockPos(0, 1, 0),
                    new BlockPos(0, 2, 0),
                    new BlockPos(1, 1, 0),
                    new BlockPos(1, 2, 0))),
            new TrackKit().row(0, 0, 0, UP, EAST, 2)
                .trackAt(0, 0, 0)
                .lane());
        assertEquals(
            new HashSet<>(
                Arrays.asList(
                    new BlockPos(0, 0, 1),
                    new BlockPos(0, 1, 1),
                    new BlockPos(1, 0, 0),
                    new BlockPos(1, 1, 0),
                    new BlockPos(1, 0, 1),
                    new BlockPos(1, 1, 1))),
            new TrackKit().outer(0, 0, 0, SOUTH, EAST)
                .trackAt(0, 0, 0)
                .lane());
        // An inner edge is hidden
        assertEquals(
            Collections.emptySet(),
            new TrackKit().inner(0, 0, 0, SOUTH, EAST)
                .trackAt(0, 0, 0)
                .lane());
    }

    /** Beside, behind and below every part, but not where the platform drives. */
    @Test
    void whereAPowerUnitCounts() {
        TrackKit kit = new TrackKit().row(0, 0, 0, SOUTH, UP, 2);
        Set<BlockPos> spots = kit.trackAt(0, 0, 0)
            .powerUnitSpots();
        assertEquals(
            new HashSet<>(
                Arrays.asList(
                    new BlockPos(0, -1, 0),
                    new BlockPos(0, 2, 0),
                    new BlockPos(1, 0, 0),
                    new BlockPos(1, 1, 0),
                    new BlockPos(-1, 0, 0),
                    new BlockPos(-1, 1, 0),
                    new BlockPos(0, 0, -1),
                    new BlockPos(0, 1, -1))),
            spots);
    }

    /** It touches a rail, but the platform would have to drive through it. */
    @Test
    void aPowerUnitInTheLaneDoesNotCount() {
        Track track = new TrackKit().outer(0, 0, 0, SOUTH, EAST)
            .trackAt(0, 0, 0);
        assertFalse(
            track.powerUnitSpots()
                .contains(new BlockPos(0, 0, 1)));
        assertFalse(
            track.powerUnitSpots()
                .contains(new BlockPos(1, 0, 0)));
        assertTrue(
            track.powerUnitSpots()
                .contains(new BlockPos(0, 0, -1)));
    }

    @Test
    void onlyTheCalledButtonStaysLit() {
        Track track = new TrackKit().button(0, 0, 0, UP, EAST)
            .button(1, 0, 0, UP, EAST)
            .button(2, 0, 0, UP, EAST)
            .trackAt(0, 0, 0);
        StopPoint called = stopPoint(1, 0, 0, UP);
        assertEquals(
            new HashSet<>(Arrays.asList(stopPoint(0, 0, 0, UP), stopPoint(2, 0, 0, UP))),
            new HashSet<>(TrackMap.uncalledButtons(track, Collections.singletonList(new CalledTo(called)))));
        assertEquals(
            3,
            TrackMap.uncalledButtons(track, Collections.emptyList())
                .size());
    }

    /** A platform on its way to this button. */
    private static final class CalledTo implements ITrackPlatform {

        private final StopPoint button;

        private CalledTo(StopPoint button) {
            this.button = button;
        }

        @Override
        public StopPoint lastStop() {
            return button;
        }

        @Override
        public boolean isCalled() {
            return true;
        }

        @Override
        public boolean isCalledTo(StopPoint stopPoint) {
            return stopPoint.equals(button);
        }

        @Override
        public boolean isOccupied() {
            return false;
        }

        @Override
        public void checkRail() {}
    }
}
