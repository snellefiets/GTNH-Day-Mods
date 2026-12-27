package com.snellefiets.daylift.ride;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.BiPredicate;

import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.Track;

/** Searches for routes through a track: following a key, to a button or down without steam. Without a world. */
public final class RouteFinder {

    /** It plans this far ahead. */
    static final int AHEAD = 128;

    private final Track track;
    private final Free free;

    /** Can one get from one stop point to the next without anything being in the way? */
    public interface Free {

        boolean isFree(StopPoint from, StopPoint to);
    }

    /** What a second, queued key does. */
    interface Queued {

        /**
         * @param turnedSince the view has turned along by this much since the beginning of the route
         * @return where the key leads at this junction, null if it does nothing there
         */
        ForgeDirection direction(StopPoint junction, double turnedSince);
    }

    /** One can set off here. */
    static final class Departure {

        final Stop stop;
        final ForgeDirection direction;

        Departure(Stop stop, ForgeDirection direction) {
            this.stop = stop;
            this.direction = direction;
        }
    }

    /** Following a key. */
    static final class KeyRoute {

        static final int NO_TURN = -1;

        final List<Stop> stops = new ArrayList<>();
        /** It would go on further. */
        boolean open;
        /** After this many stops it turns with the queued key. */
        int turnAfter = NO_TURN;
    }

    /** A route to a target may begin here. */
    static final class Start {

        final Stop stop;
        /** Number of the stop on the present route. */
        final int index;
        /** It is still this far away from the stop. */
        final double distance;

        Start(Stop stop, int index, double distance) {
            this.stop = stop;
            this.index = index;
            this.distance = distance;
        }
    }

    /** A route to a target. */
    public static final class FoundRoute {

        final Start start;
        /** All stops after the start. */
        final List<Stop> stops;
        public final double length;

        private FoundRoute(Node target) {
            LinkedList<Stop> chain = new LinkedList<>();
            for (Node node = target; node.previous != null; node = node.previous) chain.addFirst(node.stop);
            start = target.start;
            stops = chain;
            length = target.length;
        }

        /** Every block that it touches on the way. */
        public Set<BlockPos> positions() {
            Set<BlockPos> positions = new HashSet<>();
            for (Stop stop : stops) {
                positions.add(stop.point.rail);
                positions.add(stop.point.inFront());
            }
            return positions;
        }

        /** Every stop point on the way, the start first. */
        public List<StopPoint> stopPoints() {
            List<StopPoint> points = new ArrayList<>();
            points.add(start.stop.point);
            for (Stop stop : stops) points.add(stop.point);
            return points;
        }
    }

    private static final class Node {

        final Start start;
        final Stop stop;
        final Node previous;
        final double length;

        private Node(Start start, Stop stop, Node previous, double length) {
            this.start = start;
            this.stop = stop;
            this.previous = previous;
            this.length = length;
        }
    }

    public RouteFinder(Track track, Free free) {
        this.track = track;
        this.free = free;
    }

    // region Following a key

    /** Where this key leads from a standstill. At the foot of a wall there can be two options, the better one first. */
    List<Departure> departures(Stop here, Key key, float yaw) {
        List<Departure> found = new ArrayList<>();
        for (Stop stop : stopsHere(here, yaw)) {
            ForgeDirection direction = direction(stop.point, key, yaw);
            if (direction != null) found.add(new Departure(stop, direction));
        }
        return found;
    }

    ForgeDirection direction(StopPoint stopPoint, Key key, float yaw) {
        return KeyRules.direction(key, yaw, stopPoint.face, direction -> track.neighbor(stopPoint, direction) != null);
    }

    /**
     * At the foot of a wall it stands in front of the rail in the wall and at the same time above the one in the floor.
     * There the wall counts first. But whoever looks away from it wants to go forwards across the floor and not up.
     */
    private List<Stop> stopsHere(Stop here, float yaw) {
        for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
            StopPoint neighbor = track.neighbor(here.point, direction);
            if (neighbor == null) continue;
            Stop other = here.movedTo(neighbor);
            if (!Step.isSameSpot(here, other)) continue;
            Stop wall = here.point.inFloor() ? other : here;
            Stop floor = here.point.inFloor() ? here : other;
            return KeyRules.facing(yaw) == wall.point.face ? Arrays.asList(floor, wall) : Arrays.asList(wall, floor);
        }
        return Collections.singletonList(here);
    }

    /** Straight ahead and around every corner until the track ends or something is in the way. */
    KeyRoute follow(Stop from, ForgeDirection direction) {
        return follow(from, direction, (junction, turnedSince) -> null);
    }

    /** The same, but it turns at the first junction where the queued key leads somewhere. */
    KeyRoute follow(Stop from, ForgeDirection startDirection, Queued queued) {
        KeyRoute keyRoute = new KeyRoute();
        Stop here = from;
        ForgeDirection direction = startDirection;
        double turnedSince = 0;
        for (int i = 0; i <= AHEAD; i++) {
            if (keyRoute.turnAfter == KeyRoute.NO_TURN && track.isJunction(here.point)) {
                ForgeDirection turned = turn(direction, queued.direction(here.point, turnedSince));
                if (turned != direction) keyRoute.turnAfter = i;
                direction = turned;
            }
            StopPoint next = track.neighbor(here.point, direction);
            if (next == null || !free.isFree(here.point, next)) return keyRoute;
            if (i == AHEAD) break;
            Stop there = here.movedTo(next);
            if (Step.isWallCorner(here.point, next)) turnedSince += Step.rotation(here, there);
            direction = Step.arrival(here.point, next);
            keyRoute.stops.add(there);
            here = there;
        }
        keyRoute.open = true;
        return keyRoute;
    }

    /** The queued key only leads to the side. Straight on it changes nothing, and back would undo the way. */
    private static ForgeDirection turn(ForgeDirection direction, ForgeDirection queued) {
        return queued == null || queued == direction.getOpposite() ? direction : queued;
    }

    // endregion
    // region To a target

    /**
     * The fastest route to this stop point, null if none is free. Going around a corner counts as much as it takes.
     *
     * @param starts it may set off from each of these
     */
    FoundRoute to(StopPoint target, List<Start> starts, double cornerLength) {
        for (Node node : search(starts, cornerLength, (from, to) -> true)) {
            if (node.stop.point.equals(target)) return new FoundRoute(node);
        }
        return null;
    }

    /**
     * Without steam: to the nearest button that can be reached without going up, otherwise to the lowest position, if
     * there are several to the nearest one.
     */
    FoundRoute creep(List<Start> starts, double cornerLength) {
        Node lowest = null;
        for (Node node : search(starts, cornerLength, (from, to) -> height(to) <= height(from))) {
            if (track.hasButton(node.stop.point)) return new FoundRoute(node);
            if (lowest == null || height(node.stop) < height(lowest.stop)) lowest = node;
        }
        return lowest == null ? null : new FoundRoute(lowest);
    }

    private static int height(Stop stop) {
        return stop.point.inFront().y;
    }

    /** Everything that can be reached, the nearest first. */
    private Collection<Node> search(List<Start> starts, double cornerLength, BiPredicate<Stop, Stop> mayGo) {
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble(node -> node.length));
        for (Start start : starts) open.add(new Node(start, start.stop, null, start.distance));
        Map<Stop, Node> done = new HashMap<>();
        List<Node> inOrder = new ArrayList<>();
        // First, because looking into the world for obstacles takes the longest
        BiPredicate<Stop, Stop> mayGoOn = mayGo.and((from, to) -> !done.containsKey(to));
        while (!open.isEmpty()) {
            Node node = open.poll();
            if (done.putIfAbsent(node.stop, node) != null) continue;
            inOrder.add(node);
            for (Stop there : reachableFrom(node.stop, mayGoOn)) {
                double length = node.length + Step.length(node.stop, there, cornerLength);
                open.add(new Node(node.start, there, node, length));
            }
        }
        return inOrder;
    }

    private List<Stop> reachableFrom(Stop here, BiPredicate<Stop, Stop> mayGo) {
        List<Stop> found = new ArrayList<>();
        for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
            StopPoint neighbor = track.neighbor(here.point, direction);
            if (neighbor == null) continue;
            Stop there = here.movedTo(neighbor);
            if (mayGo.test(here, there) && free.isFree(here.point, neighbor)) found.add(there);
        }
        return found;
    }

    // endregion
}
