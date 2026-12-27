package com.snellefiets.daylift.track;

import static net.minecraftforge.common.util.ForgeDirection.DOWN;
import static net.minecraftforge.common.util.ForgeDirection.EAST;
import static net.minecraftforge.common.util.ForgeDirection.NORTH;
import static net.minecraftforge.common.util.ForgeDirection.SOUTH;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static net.minecraftforge.common.util.ForgeDirection.WEST;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.function.Predicate;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

/** At which end the track grows after a click. */
class EndChoiceTest {

    private static final Predicate<RailEnd> NOTHING_ATTACHED = end -> false;

    private static TrackPart part(TrackPartType type, ForgeDirection face, ForgeDirection runDirection) {
        return new TrackPart(type, type.metaWithEnd(new RailEnd(face, runDirection)), false);
    }

    private static ForgeDirection grows(TrackPart clicked, ClickSpot spot) {
        return EndChoice.of(clicked, TrackPartType.RAIL, spot, NOTHING_ATTACHED).direction;
    }

    /** No matter where it is clicked. */
    @Test
    void aColumnGrowsUpwards() {
        TrackPart column = part(TrackPartType.RAIL, SOUTH, UP);
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            assertEquals(new RailEnd(SOUTH, UP), EndChoice.of(column, TrackPartType.RAIL, center(side), end -> false));
            assertEquals(
                new RailEnd(SOUTH, UP),
                EndChoice.of(column, TrackPartType.OUTER_EDGE, center(side), end -> true));
        }
    }

    /** It never fits on top, there the track would run into the wall. */
    @Test
    void anInnerEdgeGoesBelowTheColumn() {
        TrackPart column = part(TrackPartType.RAIL, WEST, UP);
        assertEquals(
            new RailEnd(WEST, DOWN),
            EndChoice.of(column, TrackPartType.INNER_EDGE, center(WEST), NOTHING_ATTACHED));
    }

    private static ClickSpot center(ForgeDirection side) {
        return new ClickSpot(side, 0.5 + side.offsetX * 0.5, 0.5 + side.offsetY * 0.5, 0.5 + side.offsetZ * 0.5);
    }

    @Test
    void aRailInTheFloorGrowsWhereItWasClicked() {
        TrackPart floor = part(TrackPartType.RAIL, UP, EAST);
        assertEquals(EAST, grows(floor, new ClickSpot(UP, 0.8, 1, 0.5)));
        assertEquals(WEST, grows(floor, new ClickSpot(UP, 0.1, 1, 0.9)));
        // On the end face it is the end there, even right at the other edge
        assertEquals(EAST, grows(floor, new ClickSpot(EAST, 1, 0.5, 0)));
        assertEquals(WEST, grows(floor, new ClickSpot(WEST, 0, 0.5, 1)));
    }

    @Test
    void aJunctionGrowsInAllFourDirections() {
        TrackPart junction = part(TrackPartType.JUNCTION, SOUTH, UP);
        assertEquals(UP, grows(junction, new ClickSpot(SOUTH, 0.6, 0.9, 1)));
        assertEquals(DOWN, grows(junction, new ClickSpot(SOUTH, 0.4, 0.1, 1)));
        assertEquals(EAST, grows(junction, new ClickSpot(SOUTH, 0.9, 0.6, 1)));
        assertEquals(WEST, grows(junction, new ClickSpot(SOUTH, 0.1, 0.4, 1)));
    }

    /** The edge has a rail on one side: the next one goes to the other, no matter where it was clicked. */
    @Test
    void anEdgeGrowsAtItsFreeEnd() {
        TrackPart edge = part(TrackPartType.OUTER_EDGE, SOUTH, DOWN);
        RailEnd onTheWall = new RailEnd(SOUTH, DOWN);
        RailEnd onTheRoof = new RailEnd(UP, NORTH);
        ClickSpot atTheWall = new ClickSpot(SOUTH, 0.5, 0.1, 1);
        assertEquals(onTheRoof, EndChoice.of(edge, TrackPartType.RAIL, atTheWall, onTheWall::equals));
        assertEquals(onTheWall, EndChoice.of(edge, TrackPartType.RAIL, atTheWall, onTheRoof::equals));
        // Both free or both occupied: the click decides
        assertEquals(onTheWall, EndChoice.of(edge, TrackPartType.RAIL, atTheWall, end -> false));
        assertEquals(onTheWall, EndChoice.of(edge, TrackPartType.RAIL, atTheWall, end -> true));
    }
}
