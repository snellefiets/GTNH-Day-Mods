package com.snellefiets.daylift.track;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Builds small tracks in memory, just as the player does with right-clicks. */
class DirectionChoiceTest {

    private static final String CENTER = "0 0 0";
    private static final ForgeDirection UP = ForgeDirection.UP;
    private static final ForgeDirection DOWN = ForgeDirection.DOWN;
    private static final TrackPartType[] EDGES = { TrackPartType.OUTER_EDGE, TrackPartType.INNER_EDGE };
    private static final RailEnd PREFERRED = new RailEnd(ForgeDirection.SOUTH, UP);

    /** The type and the metadata per position. */
    private final Map<String, Object[]> world = new HashMap<>();

    @BeforeEach
    void emptyWorld() {
        world.clear();
    }

    @Test
    void whatRunsInRunsOutAtTheOtherEnd() {
        for (TrackPartType edge : EDGES) for (int meta : edge.metas()) {
            List<RailEnd> ends = edge.ends(meta);
            assertEquals(ends.get(1), edge.otherEnd(meta, ends.get(0)));
            assertEquals(ends.get(0), edge.otherEnd(meta, ends.get(1)));
        }
    }

    /** Every end of a track, every edge that fits there, and behind it a rail again. */
    @Test
    void aroundEachOuterAndInnerEdge() {
        int cases = 0;
        for (TrackPartType edge : EDGES) for (int meta : edge.metas()) for (RailEnd entry : edge.ends(meta)) {
            world.clear();
            place(entry.direction, TrackPartType.RAIL, entry.counterpart());
            world.put(CENTER, new Object[] { edge, edge.metaWithEnd(entry) });
            RailEnd exit = edge.otherEnd(meta, entry);
            place(exit.direction, TrackPartType.RAIL, exit.counterpart());
            assertEquals(2, connections(CENTER), edge + " " + meta);
            // Outside it goes on behind the old face, inside in front of it
            boolean outer = edge == TrackPartType.OUTER_EDGE;
            assertEquals(outer ? entry.face.getOpposite() : entry.face, exit.direction);
            cases++;
        }
        assertEquals(32, cases);
    }

    @Test
    void stepMadeOfBothEdges() {
        for (ForgeDirection from : TrackPartType.WALLS) {
            world.clear();
            RailEnd entry = new RailEnd(UP, from);
            place(from, TrackPartType.RAIL, entry.counterpart());
            int innerMeta = TrackPartType.INNER_EDGE.metaWithEnd(entry);
            world.put(CENTER, new Object[] { TrackPartType.INNER_EDGE, innerMeta });
            RailEnd upEnd = TrackPartType.INNER_EDGE.otherEnd(innerMeta, entry);
            place(UP, TrackPartType.OUTER_EDGE, upEnd.counterpart());
            assertEquals(2, connections(CENTER));
            // At the top it runs on in the floor, away from the first rail
            assertTrue(
                TrackPartType.OUTER_EDGE.ends((Integer) world.get(pos(UP))[1])
                    .contains(new RailEnd(UP, from.getOpposite())));
        }
    }

    @Test
    void aThirdRailChangesNothingNorDoesRemoving() {
        RailEnd entry = new RailEnd(ForgeDirection.SOUTH, ForgeDirection.WEST);
        place(ForgeDirection.WEST, TrackPartType.RAIL, entry.counterpart());
        int meta = TrackPartType.OUTER_EDGE.metaWithEnd(entry);
        world.put(CENTER, new Object[] { TrackPartType.OUTER_EDGE, meta });
        RailEnd exit = TrackPartType.OUTER_EDGE.otherEnd(meta, entry);
        place(exit.direction, TrackPartType.RAIL, exit.counterpart());
        place(UP, TrackPartType.RAIL, new RailEnd(ForgeDirection.SOUTH, DOWN));
        assertEquals(meta, world.get(CENTER)[1]);
        world.remove(pos(exit.direction));
        align();
        assertEquals(meta, world.get(CENTER)[1]);
        assertEquals(1, connections(CENTER));
    }

    /**
     * Placed freely, everything points to the player, rails run vertically or in the floor in the viewing direction.
     */
    @Test
    void withoutNeighborsThePreferenceCounts() {
        for (ForgeDirection wall : TrackPartType.WALLS) {
            RailEnd upEnd = new RailEnd(wall, UP);
            RailEnd floorEnd = new RailEnd(UP, wall);
            for (TrackPartType type : TrackPartType.values()) {
                assertTrue(
                    type.hasFace(DirectionChoice.whenPlaced(type, end -> false, upEnd), wall),
                    type + " " + wall);
                assertTrue(type.hasFace(DirectionChoice.whenPlaced(type, end -> false, floorEnd), UP), type + " floor");
            }
            assertEquals(
                TrackPartType.WALLS.indexOf(wall),
                DirectionChoice.whenPlaced(TrackPartType.RAIL, end -> false, upEnd));
            int floorMeta = DirectionChoice.whenPlaced(TrackPartType.RAIL, end -> false, floorEnd);
            assertTrue(
                TrackPartType.RAIL.ends(floorMeta)
                    .contains(floorEnd));
        }
    }

    @Test
    void staysSeparateNextToAColumn() {
        place(ForgeDirection.EAST, TrackPartType.RAIL, new RailEnd(ForgeDirection.SOUTH, UP));
        for (TrackPartType type : TrackPartType.values()) {
            world.put(
                CENTER,
                new Object[] { type, DirectionChoice.whenPlaced(type, end -> runsHere(CENTER, end), PREFERRED) });
            assertEquals(0, connections(CENTER), type.toString());
        }
    }

    /** On each side next door there is nothing or a part that runs towards this spot on one of the allowed faces. */
    private static List<Set<RailEnd>> allSurroundings() {
        List<Set<RailEnd>> all = new ArrayList<>();
        all.add(new HashSet<>());
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            for (Set<RailEnd> soFar : new ArrayList<>(all)) {
                for (RailEnd end : possible(side)) {
                    Set<RailEnd> more = new HashSet<>(soFar);
                    more.add(end);
                    all.add(more);
                }
            }
        }
        return all;
    }

    private static List<RailEnd> possible(ForgeDirection side) {
        List<RailEnd> ends = new ArrayList<>();
        for (ForgeDirection face : ForgeDirection.VALID_DIRECTIONS) {
            boolean crosswise = face != side && face != side.getOpposite();
            if (crosswise && face != DOWN) ends.add(new RailEnd(face, side));
        }
        return ends;
    }

    private static Set<RailEnd> connected(TrackPartType type, int meta, Set<RailEnd> surroundings) {
        Set<RailEnd> both = new HashSet<>(type.ends(meta));
        both.retainAll(surroundings);
        return both;
    }

    @Test
    void whatIsAttachedToAnEdgeStaysAttached() {
        List<Set<RailEnd>> all = allSurroundings();
        assertEquals(6400, all.size());
        for (TrackPartType edge : EDGES) {
            int cases = 0;
            for (Set<RailEnd> surroundings : all) for (int meta : edge.metas()) {
                if (DirectionChoice.whenNeighborChanged(edge, surroundings::contains, meta) != meta) continue;
                Set<RailEnd> attached = connected(edge, meta, surroundings);
                for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
                    if (surroundings.stream()
                        .anyMatch(end -> end.direction == side)) continue;
                    for (RailEnd added : possible(side)) {
                        Set<RailEnd> after = new HashSet<>(surroundings);
                        after.add(added);
                        int now = DirectionChoice.whenNeighborChanged(edge, after::contains, meta);
                        int most = connected(edge, now, after).size();
                        assertTrue(
                            connected(edge, now, after).containsAll(attached),
                            surroundings + ", "
                                + edge
                                + " "
                                + meta
                                + " attached "
                                + attached
                                + ", added "
                                + added
                                + ": now "
                                + now);
                        // If more is possible without detaching anything, it does that too
                        for (int otherMeta : edge.metas()) {
                            Set<RailEnd> there = connected(edge, otherMeta, after);
                            assertFalse(there.containsAll(attached) && there.size() > most);
                        }
                        cases++;
                    }
                }
            }
            assertTrue(cases > 10000, edge + ": " + cases + " cases");
        }
    }

    @Test
    void aNewPartConnectsAsMuchAsPossible() {
        for (TrackPartType type : TrackPartType.values()) for (Set<RailEnd> surroundings : allSurroundings()) {
            for (ForgeDirection towardsPlayer : TrackPartType.WALLS) {
                RailEnd preferred = new RailEnd(towardsPlayer, UP);
                int chosen = DirectionChoice.whenPlaced(type, surroundings::contains, preferred);
                int most = connected(type, chosen, surroundings).size();
                for (int meta : type.metas()) {
                    int there = connected(type, meta, surroundings).size();
                    assertTrue(there <= most);
                    // In a tie it points to the player
                    if (there == most && type.hasFace(meta, towardsPlayer))
                        assertTrue(type.hasFace(chosen, towardsPlayer));
                }
            }
        }
    }

    // Like in the game --------------------------------------------------------------------------

    /** Places a part next to the center that has this end, then the edge aligns itself. */
    private void place(ForgeDirection where, TrackPartType type, RailEnd end) {
        int meta = type.metaWithEnd(end);
        assertTrue(meta >= 0, type + " cannot have " + end);
        world.put(pos(where), new Object[] { type, meta });
        align();
    }

    private void align() {
        Object[] center = world.get(CENTER);
        if (center == null) return;
        center[1] = DirectionChoice
            .whenNeighborChanged((TrackPartType) center[0], end -> runsHere(CENTER, end), (Integer) center[1]);
    }

    private int connections(String pos) {
        Object[] part = world.get(pos);
        int count = 0;
        for (RailEnd end : ((TrackPartType) part[0]).ends((Integer) part[1])) if (runsHere(pos, end)) count++;
        return count;
    }

    private boolean runsHere(String pos, RailEnd end) {
        String[] coords = pos.split(" ");
        ForgeDirection direction = end.direction;
        Object[] part = world.get(
            (Integer.parseInt(coords[0]) + direction.offsetX) + " "
                + (Integer.parseInt(coords[1]) + direction.offsetY)
                + " "
                + (Integer.parseInt(coords[2]) + direction.offsetZ));
        return part != null && ((TrackPartType) part[0]).ends((Integer) part[1])
            .contains(end.counterpart());
    }

    private static String pos(ForgeDirection where) {
        return where.offsetX + " " + where.offsetY + " " + where.offsetZ;
    }
}
