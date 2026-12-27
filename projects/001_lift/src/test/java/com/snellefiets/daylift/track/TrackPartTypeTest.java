package com.snellefiets.daylift.track;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

class TrackPartTypeTest {

    @Test
    void railInTheWall() {
        for (int wall = 0; wall < 4; wall++) {
            String front = TrackPartType.WALLS.get(wall)
                .toString();
            assertEnds(TrackPartType.RAIL, wall, front + ">UP", front + ">DOWN");
        }
        assertEnds(TrackPartType.RAIL, 12, "SOUTH>EAST", "SOUTH>WEST");
        assertEnds(TrackPartType.RAIL, 13, "WEST>NORTH", "WEST>SOUTH");
        assertEnds(TrackPartType.RAIL, 14, "NORTH>EAST", "NORTH>WEST");
        assertEnds(TrackPartType.RAIL, 15, "EAST>NORTH", "EAST>SOUTH");
    }

    @Test
    void railInTheFloor() {
        assertEnds(TrackPartType.RAIL, 4, "UP>NORTH", "UP>SOUTH");
        assertEnds(TrackPartType.RAIL, 5, "UP>EAST", "UP>WEST");
    }

    /**
     * This is how they are in the worlds of Snellefiets (https://github.com/snellefiets/): rails with 0 to 3, up to
     * 0.2.2 with a lit button also 8 to 11, corner 7.
     */
    @Test
    void oldWorldsStayAsTheyAre() {
        for (int wall = 0; wall < 4; wall++) {
            assertEquals(wall, TrackPartType.RAIL.validMeta(wall));
            assertEquals(wall, TrackPartType.RAIL.validMeta(wall + 8));
            assertEquals(TrackPartType.RAIL.ends(wall), TrackPartType.RAIL.ends(wall + 8));
        }
        assertEnds(TrackPartType.OUTER_EDGE, 7, "EAST>DOWN", "UP>WEST");
        assertEquals(0, TrackPartType.RAIL.validMeta(6));
        assertEquals(0, TrackPartType.JUNCTION.validMeta(5));
    }

    @Test
    void junctionRunsToAllFourSides() {
        assertEnds(TrackPartType.JUNCTION, 0, "SOUTH>UP", "SOUTH>DOWN", "SOUTH>EAST", "SOUTH>WEST");
        assertEnds(TrackPartType.JUNCTION, 3, "EAST>UP", "EAST>DOWN", "EAST>NORTH", "EAST>SOUTH");
        assertEnds(TrackPartType.JUNCTION, 4, "UP>NORTH", "UP>SOUTH", "UP>EAST", "UP>WEST");
    }

    @Test
    void outerAndInnerEdges() {
        assertEnds(TrackPartType.OUTER_EDGE, 0, "SOUTH>EAST", "WEST>NORTH");
        assertEnds(TrackPartType.OUTER_EDGE, 4, "SOUTH>DOWN", "UP>NORTH");
        assertEnds(TrackPartType.INNER_EDGE, 0, "SOUTH>WEST", "WEST>SOUTH");
        assertEnds(TrackPartType.INNER_EDGE, 4, "SOUTH>UP", "UP>SOUTH");
    }

    @Test
    void junctionOnlyConnectsWhatRunsTowardsIt() {
        assertTrue(areConnected(TrackPartType.JUNCTION, 0, ForgeDirection.UP, TrackPartType.RAIL, 0));
        assertTrue(areConnected(TrackPartType.JUNCTION, 0, ForgeDirection.DOWN, TrackPartType.RAIL, 0));
        assertTrue(areConnected(TrackPartType.JUNCTION, 0, ForgeDirection.WEST, TrackPartType.RAIL, 12));
        assertFalse(areConnected(TrackPartType.JUNCTION, 0, ForgeDirection.WEST, TrackPartType.RAIL, 0));
        assertFalse(areConnected(TrackPartType.JUNCTION, 0, ForgeDirection.UP, TrackPartType.RAIL, 12));
        assertFalse(areConnected(TrackPartType.JUNCTION, 0, ForgeDirection.UP, TrackPartType.RAIL, 1));
        assertTrue(areConnected(TrackPartType.JUNCTION, 0, ForgeDirection.EAST, TrackPartType.JUNCTION, 0));
        assertTrue(areConnected(TrackPartType.JUNCTION, 4, ForgeDirection.EAST, TrackPartType.RAIL, 5));
        assertFalse(areConnected(TrackPartType.JUNCTION, 4, ForgeDirection.EAST, TrackPartType.RAIL, 4));
    }

    /** This also makes sure that two rails never feel connected from only one side. */
    @Test
    void eachEndLiesFlatOnItsFace() {
        for (TrackPartType type : TrackPartType.values()) for (int meta = 0; meta < 16; meta++) {
            for (RailEnd end : type.ends(meta)) {
                assertFalse(end.direction == end.face || end.direction == end.face.getOpposite(), type + " " + meta);
                assertFalse(end.face == ForgeDirection.DOWN, "nothing hangs on the ceiling");
            }
        }
    }

    /** That is why the direction is unique as soon as something is attached. */
    @Test
    void eachEndExistsOnlyOncePerType() {
        for (TrackPartType type : TrackPartType.values()) {
            Map<String, Integer> all = new HashMap<>();
            for (int meta : type.metas()) for (RailEnd end : type.ends(meta)) {
                assertEquals(null, all.put(end.toString(), meta), type + " " + end);
                assertEquals(meta, type.metaWithEnd(end));
            }
        }
    }

    @Test
    void everyRailFitsEveryEndAndEdgesAllButTheCeiling() {
        for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
            if (face == ForgeDirection.DOWN) continue;
            for (ForgeDirection runDirection : ForgeDirection.VALID_DIRECTIONS) {
                if (runDirection == face || runDirection == face.getOpposite()) continue;
                // Something is to be attached to this end
                RailEnd counterpart = new RailEnd(face, runDirection).counterpart();
                assertTrue(TrackPartType.RAIL.metaWithEnd(counterpart) >= 0, counterpart.toString());
                assertTrue(TrackPartType.JUNCTION.metaWithEnd(counterpart) >= 0, counterpart.toString());
                assertEquals(
                    runDirection != ForgeDirection.DOWN,
                    TrackPartType.OUTER_EDGE.metaWithEnd(counterpart) >= 0,
                    "outer " + counterpart);
                assertEquals(
                    runDirection != ForgeDirection.UP,
                    TrackPartType.INNER_EDGE.metaWithEnd(counterpart) >= 0,
                    "inner " + counterpart);
            }
        }
    }

    /** Two lifts side by side and a horizontal rail next to a column stay separate. */
    @Test
    void sideBySideIsNotConnected() {
        assertFalse(areConnected(TrackPartType.RAIL, 0, ForgeDirection.EAST, TrackPartType.RAIL, 0));
        assertFalse(areConnected(TrackPartType.RAIL, 12, ForgeDirection.EAST, TrackPartType.RAIL, 0));
        assertFalse(areConnected(TrackPartType.RAIL, 12, ForgeDirection.UP, TrackPartType.RAIL, 12));
        assertTrue(areConnected(TrackPartType.RAIL, 12, ForgeDirection.EAST, TrackPartType.RAIL, 12));
        assertFalse(areConnected(TrackPartType.RAIL, 12, ForgeDirection.EAST, TrackPartType.RAIL, 14));
        assertFalse(areConnected(TrackPartType.RAIL, 4, ForgeDirection.NORTH, TrackPartType.RAIL, 5));
    }

    /** @param where on which side of the first one the second one is */
    static boolean areConnected(TrackPartType first, int firstMeta, ForgeDirection where, TrackPartType second,
        int secondMeta) {
        for (RailEnd end : first.ends(firstMeta)) {
            if (end.direction == where && second.ends(secondMeta)
                .contains(end.counterpart())) return true;
        }
        return false;
    }

    static void assertEnds(TrackPartType type, int meta, String... expected) {
        Set<String> actual = new HashSet<>();
        for (RailEnd end : type.ends(meta)) actual.add(end.toString());
        assertEquals(new HashSet<>(Arrays.asList(expected)), actual, type + " " + meta);
    }
}
