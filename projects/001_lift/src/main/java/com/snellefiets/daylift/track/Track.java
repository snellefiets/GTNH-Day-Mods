package com.snellefiets.daylift.track;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.common.util.ForgeDirection;

/**
 * Everything that belongs together: parts that connect towards each other, also side branches and loops. A lift is
 * exactly one track. Works without a world, the {@link TrackMap} finds and remembers it.
 */
public final class Track {

    /** After this many parts a search ends. */
    public static final int MAX_LENGTH = 4096;

    /** What is at a spot, null if there is no part. */
    public interface Source {

        TrackPart partAt(BlockPos pos);
    }

    private final Map<BlockPos, TrackPart> parts = new LinkedHashMap<>();
    private boolean outdated;

    private Track() {}

    /** The track that the part at this spot belongs to, or null if there is none. */
    public static Track find(BlockPos start, Source source) {
        TrackPart first = source.partAt(start);
        if (first == null) return null;
        Track track = new Track();
        track.parts.put(start, first);
        Deque<BlockPos> open = new ArrayDeque<>();
        open.add(start);
        while (!open.isEmpty()) {
            BlockPos pos = open.poll();
            for (RailEnd end : track.parts.get(pos)
                .ends()) {
                if (track.addNeighbor(pos, end, source)) open.add(pos.plus(end.direction));
            }
        }
        return track;
    }

    /** @return false if nothing new is attached at this end */
    private boolean addNeighbor(BlockPos pos, RailEnd end, Source source) {
        BlockPos neighborPos = pos.plus(end.direction);
        if (parts.containsKey(neighborPos) || length() >= MAX_LENGTH) return false;
        TrackPart part = source.partAt(neighborPos);
        if (part == null || !part.hasEnd(end.counterpart())) return false;
        parts.put(neighborPos, part);
        return true;
    }

    /** This many rails of all kinds. */
    public int length() {
        return parts.size();
    }

    public Set<BlockPos> positions() {
        return Collections.unmodifiableSet(parts.keySet());
    }

    public boolean has(StopPoint stopPoint) {
        TrackPart part = parts.get(stopPoint.rail);
        return part != null && part.hasStopPoint(stopPoint.face);
    }

    /** All stop points in front of a button. */
    public List<StopPoint> buttons() {
        List<StopPoint> found = new ArrayList<>();
        parts.forEach((pos, part) -> { if (part.hasButton) found.addAll(stopPoints(pos, part)); });
        return found;
    }

    public boolean hasButton(StopPoint stopPoint) {
        TrackPart part = parts.get(stopPoint.rail);
        return part != null && part.hasButton;
    }

    public boolean isJunction(StopPoint stopPoint) {
        TrackPart part = parts.get(stopPoint.rail);
        return part != null && part.isJunction();
    }

    /** Button or junction. */
    public boolean snaps(StopPoint stopPoint) {
        TrackPart part = parts.get(stopPoint.rail);
        return part != null && part.snaps();
    }

    private static List<StopPoint> stopPoints(BlockPos pos, TrackPart part) {
        List<StopPoint> found = new ArrayList<>();
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (part.hasStopPoint(side)) found.add(new StopPoint(pos, side));
        }
        return found;
    }

    /**
     * All blocks that have to be free: two above each other in front of each rail, at an outer edge also diagonally.
     */
    public Set<BlockPos> lane() {
        Set<BlockPos> lane = new LinkedHashSet<>();
        parts.forEach((pos, part) -> {
            BlockPos diagonal = pos;
            for (StopPoint stopPoint : stopPoints(pos, part)) {
                addTwoHigh(stopPoint.inFront(), lane);
                diagonal = diagonal.plus(stopPoint.face);
            }
            if (part.isOuterEdge()) addTwoHigh(diagonal, lane);
        });
        return lane;
    }

    /** Where a power unit counts: next to a part, no matter at which side, but not in the lane. */
    public Set<BlockPos> powerUnitSpots() {
        Set<BlockPos> spots = new LinkedHashSet<>();
        for (BlockPos pos : parts.keySet()) {
            for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) spots.add(pos.plus(side));
        }
        spots.removeAll(parts.keySet());
        spots.removeAll(lane());
        return spots;
    }

    private static void addTwoHigh(BlockPos pos, Set<BlockPos> lane) {
        lane.add(pos);
        lane.add(pos.plus(ForgeDirection.UP));
    }

    /** The next stop point in this direction, null if it does not go on there. */
    public StopPoint neighbor(StopPoint stopPoint, ForgeDirection direction) {
        return neighbor(parts::get, stopPoint, direction);
    }

    public static StopPoint neighbor(Source source, StopPoint stopPoint, ForgeDirection direction) {
        TrackPart part = source.partAt(stopPoint.rail);
        if (part == null || !part.hasStopPoint(stopPoint.face)) return null;
        // Around its own outer edge
        if (part.isOuterEdge() && part.hasStopPoint(direction)) return new StopPoint(stopPoint.rail, direction);
        RailEnd end = new RailEnd(stopPoint.face, direction);
        BlockPos neighborPos = stopPoint.rail.plus(direction);
        TrackPart next = source.partAt(neighborPos);
        boolean isConnected = part.hasEnd(end) && next != null && next.hasEnd(end.counterpart());
        if (!isConnected) return null;
        return next.isInnerEdge() ? beyondInnerEdge(source, neighborPos, end)
            : new StopPoint(neighborPos, stopPoint.face);
    }

    /** Through the inner edge onto the other face. There it is the same block, only in front of another rail. */
    private static StopPoint beyondInnerEdge(Source source, BlockPos edge, RailEnd end) {
        StopPoint beyond = new StopPoint(edge.plus(end.face), end.direction.getOpposite());
        TrackPart there = source.partAt(beyond.rail);
        boolean isConnected = there != null && there.hasStopPoint(beyond.face)
            && there.hasEnd(new RailEnd(beyond.face, end.face.getOpposite()));
        return isConnected ? beyond : null;
    }

    /** Something has changed here, next time it is searched again. */
    void forget() {
        outdated = true;
    }

    public boolean isOutdated() {
        return outdated;
    }
}
