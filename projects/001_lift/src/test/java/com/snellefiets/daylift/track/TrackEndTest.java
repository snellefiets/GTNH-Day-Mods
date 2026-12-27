package com.snellefiets.daylift.track;

import static net.minecraftforge.common.util.ForgeDirection.DOWN;
import static net.minecraftforge.common.util.ForgeDirection.EAST;
import static net.minecraftforge.common.util.ForgeDirection.NORTH;
import static net.minecraftforge.common.util.ForgeDirection.SOUTH;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static net.minecraftforge.common.util.ForgeDirection.WEST;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Where the next part goes when the track is clicked somewhere in the middle. */
class TrackEndTest {

    private static TrackEnd find(TrackKit kit, BlockPos start, RailEnd towards) {
        return TrackEnd.find(start, towards, kit, pos -> true);
    }

    @Test
    void toTheTopOfTheColumn() {
        TrackEnd end = find(new TrackKit().row(0, 0, 0, SOUTH, UP, 9), new BlockPos(0, 2, 0), new RailEnd(SOUTH, UP));
        assertEquals(TrackEnd.Kind.OPEN, end.kind);
        assertEquals(new BlockPos(0, 8, 0), end.pos);
        assertEquals(new RailEnd(SOUTH, UP), end.end);
    }

    /** Over the edge onto the roof, and straight on at the junction there. */
    @Test
    void aroundCornersAndAcrossJunctions() {
        TrackKit kit = new TrackKit().row(0, 0, 0, SOUTH, UP, 3)
            .outer(0, 3, 0, SOUTH, UP)
            .junction(0, 3, -1, UP)
            .row(0, 3, -2, UP, NORTH, 2)
            .row(1, 3, -1, UP, EAST, 3);
        TrackEnd end = find(kit, new BlockPos(0, 0, 0), new RailEnd(SOUTH, UP));
        assertEquals(TrackEnd.Kind.OPEN, end.kind);
        assertEquals(new BlockPos(0, 3, -3), end.pos);
        assertEquals(new RailEnd(UP, NORTH), end.end);
    }

    /** What runs past there does not belong to it. */
    @Test
    void endsBeforeAPartThatRunsCrosswise() {
        TrackKit kit = new TrackKit().row(0, 0, 0, SOUTH, UP, 3)
            .rail(0, 3, 0, SOUTH, EAST);
        assertEquals(new BlockPos(0, 2, 0), find(kit, new BlockPos(0, 0, 0), new RailEnd(SOUTH, UP)).pos);
    }

    @Test
    void nobodyKnowsWhatIsNotLoaded() {
        TrackKit kit = new TrackKit().row(0, 0, 0, UP, EAST, 40);
        TrackEnd end = TrackEnd.find(new BlockPos(0, 0, 0), new RailEnd(UP, EAST), kit, pos -> pos.x < 16);
        assertEquals(TrackEnd.Kind.NOT_LOADED, end.kind);
        assertEquals(new BlockPos(15, 0, 0), end.pos);
    }

    @Test
    void aLoopHasNoEnd() {
        // Once around the outside of a pillar
        TrackKit kit = new TrackKit().outer(0, 0, 0, SOUTH, EAST)
            .outer(0, 0, -1, EAST, NORTH)
            .outer(-1, 0, -1, NORTH, WEST)
            .outer(-1, 0, 0, WEST, SOUTH);
        assertEquals(TrackEnd.Kind.LOOP, find(kit, new BlockPos(0, 0, 0), new RailEnd(SOUTH, WEST)).kind);
        assertEquals(TrackEnd.Kind.LOOP, find(kit, new BlockPos(0, 0, 0), new RailEnd(EAST, NORTH)).kind);
    }

    @Test
    void anInnerEdgeLeadsOnToo() {
        TrackKit kit = new TrackKit().row(0, 0, 1, UP, SOUTH, 3)
            .inner(0, 0, 0, UP, SOUTH)
            .row(0, 1, 0, SOUTH, UP, 3);
        assertEquals(new BlockPos(0, 0, 3), find(kit, new BlockPos(0, 3, 0), new RailEnd(SOUTH, DOWN)).pos);
    }

    @Test
    void veryLongTracksAreNotFollowedForever() {
        TrackKit kit = new TrackKit().row(0, 0, 0, UP, EAST, Track.MAX_LENGTH + 10);
        assertEquals(TrackEnd.Kind.NOT_LOADED, find(kit, new BlockPos(0, 0, 0), new RailEnd(UP, EAST)).kind);
        assertEquals(new BlockPos(0, 0, 0), find(kit, new BlockPos(5, 0, 0), new RailEnd(UP, WEST)).pos);
    }
}
