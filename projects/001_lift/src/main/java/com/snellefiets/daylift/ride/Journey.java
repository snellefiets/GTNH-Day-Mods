package com.snellefiets.daylift.ride;

import java.util.ArrayList;
import java.util.List;

import com.snellefiets.daylift.DayLiftConfig;
import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.Track;

/** Where a platform is on its route, where it is going and where the ride began. Works without a world. */
public final class Journey {

    /** If fewer stops are left, the route gets extended. */
    private static final int FEW_LEFT = 32;
    private static final double NOWHERE = Double.NaN;

    private Route route;
    private double position;
    private double target;
    private double start;
    /** 1 or -1, see {@link Route}. When standing still, it was last driving that way. */
    private int heading = 1;
    /** The route follows a key and would go on beyond its end. */
    private boolean open;
    /** Here it turns with the queued key. */
    private double turnAt = NOWHERE;

    /** It stands at this stop from now on. */
    public void attach(Stop stop) {
        route = Route.standing(stop, cornerLength());
        position = 0;
        target = 0;
        start = 0;
    }

    /** A quarter turn is this long on the route. */
    private static double cornerLength() {
        return DayLiftConfig.Ride.cornerSeconds * DayLiftConfig.Ride.blocksPerSecond;
    }

    // region Where it is

    public Route route() {
        return route;
    }

    public double position() {
        return position;
    }

    public double target() {
        return target;
    }

    public double start() {
        return start;
    }

    int heading() {
        return heading;
    }

    public Pose pose() {
        return route.pose(position);
    }

    public Pose poseAt(double place) {
        return route.pose(place);
    }

    /** The last stop where it was. In the middle of a turn its cart still has the old direction. */
    public Stop lastStop() {
        return route.stop(route.foremost(position, -heading));
    }

    public boolean standsAtStop() {
        return route.standsAtStop(position);
    }

    /** The stops at this place, at the foot of a wall there are two. On the way the two that it is between. */
    public List<Stop> stopsHere() {
        int back = route.back(position);
        int front = route.front(position);
        List<Stop> stops = new ArrayList<>();
        for (int i = Math.min(back, front); i <= Math.max(back, front); i++) stops.add(route.stop(i));
        return stops;
    }

    double viewTurn() {
        return route.viewTurn(position);
    }

    // endregion
    // region Moving

    public void aimAt(double newTarget) {
        target = newTarget;
        if (Math.abs(target - position) > RideRules.TOLERANCE) heading = target > position ? 1 : -1;
    }

    void aimAtEnd() {
        aimAt(route.end(heading));
    }

    /** Where it is after one tick. */
    public double next(double speed) {
        return RideRules.step(position, target, speed);
    }

    public void moveTo(double place) {
        position = place;
    }

    public boolean hasArrived() {
        return position == target;
    }

    void startHere() {
        start = position;
    }

    // endregion
    // region Following a key

    void followKey(boolean goesOnBeyond) {
        open = goesOnBeyond;
    }

    /** The route ends where it ends, and it does not turn anymore. */
    public void stopFollowingKey() {
        open = false;
        turnAt = NOWHERE;
    }

    /** @param length from the anchor on, the way until it turns */
    void turnAfter(int anchor, double length) {
        turnAt = route.position(anchor) + heading * length;
    }

    void doNotTurn() {
        turnAt = NOWHERE;
    }

    boolean hasReachedTurn() {
        return (position - turnAt) * heading >= 0;
    }

    /** Following a key it will soon be at the end of what is planned. */
    public boolean needsMoreRoute() {
        return open && Math.abs(route.next(position, heading) - route.foremost(target, heading)) < FEW_LEFT;
    }

    // endregion
    // region Where it can stop

    /** If a call is interrupted: the stop in front of it, vertically the lower one. */
    public double stopAhead() {
        return lowerOr(route.foremost(position, heading));
    }

    /** If it has to stop at once: the last stop, vertically the lower one. */
    public double stopBehind() {
        return lowerOr(route.foremost(position, -heading));
    }

    /** Upwards the plate would slip through the feet of a player, so vertically it is always the lower one. */
    private double lowerOr(int horizontally) {
        int front = route.foremost(position, heading);
        int back = route.foremost(position, -heading);
        int difference = height(front) - height(back);
        if (difference == 0) return route.position(horizontally);
        return route.position(difference < 0 ? front : back);
    }

    private int height(int index) {
        return route.stop(index).point.inFront().y;
    }

    /** Somebody is standing in front: back to where it came from, otherwise the rider could not get out. */
    public double wayBack() {
        return route.position(route.foremost(position, target > position ? -1 : 1));
    }

    /** @param seen where the rider sees the platform */
    public double nextStop(double seen) {
        return route.position(route.foremost(seenPlace(seen), heading));
    }

    /** @param seen where the rider sees the platform while releasing the key */
    public double stopAfterRelease(double seen) {
        return route.stopAfterRelease(seenPlace(seen), start, heading, DayLiftConfig.Ride.snapBlocks);
    }

    private double seenPlace(double seen) {
        return route.clamp(RideRules.seen(position, seen));
    }

    // endregion
    // region Finding a route

    /** The fastest route to this stop point, null if none is free. */
    public RouteFinder.FoundRoute findRoute(RouteFinder finder, StopPoint to) {
        return finder.to(to, starts(), presentCornerLength());
    }

    /** The way down without steam, null if it cannot even start. */
    public RouteFinder.FoundRoute findWayDown(RouteFinder finder) {
        List<RouteFinder.Start> notAbove = starts();
        double height = pose().y + RideRules.TOLERANCE;
        if (!standsAtStop()) notAbove.removeIf(from -> from.stop.point.inFront().y > height);
        return finder.creep(notAbove, presentCornerLength());
    }

    private double presentCornerLength() {
        return standsAtStop() ? cornerLength() : route.cornerLength();
    }

    /** When standing still the one stop, on the way the two that it is between, the front one first. */
    private List<RouteFinder.Start> starts() {
        List<RouteFinder.Start> starts = new ArrayList<>();
        if (standsAtStop()) {
            starts.add(startAt(route.front(position)));
        } else {
            starts.add(startAt(route.foremost(position, heading)));
            starts.add(startAt(route.foremost(position, -heading)));
        }
        return starts;
    }

    private RouteFinder.Start startAt(int index) {
        return new RouteFinder.Start(route.stop(index), index, Math.abs(route.position(index) - position));
    }

    // endregion
    // region Taking a route

    /** @return where it goes now */
    public double take(RouteFinder.FoundRoute found, Track track) {
        if (standsAtStop()) {
            boolean moves = takeRoute(route.stop(route.front(position)), found.stops, track);
            return moves ? route.end(heading) : position;
        }
        int anchor = found.start.index;
        heading = route.position(anchor) > position ? 1 : -1;
        changeRoute(anchor, found.stops, track);
        return route.end(heading);
    }

    /**
     * From a standstill it takes this route. If it goes back to where it came from, it runs backwards, otherwise on
     * with the same heading. This way it always fits what the client already knows.
     *
     * @param here the first stop at this position
     * @return false if it does not move by this
     */
    boolean takeRoute(Stop here, List<Stop> after, Track track) {
        Stop first = firstSomewhereElse(here, after);
        if (first == null) return false;
        int cameFrom = route.next(position, -heading);
        boolean goesBack = cameFrom >= 0 && first.equals(route.stop(cameFrom));
        if (goesBack) heading = -heading;
        int anchor = route.foremost(position, heading);
        Stop last = route.stop(anchor);
        List<Stop> newStops = new ArrayList<>(after);
        if (!last.equals(here)) {
            // Two stops at the same place: the anchor is the other one of the two
            boolean goesOnThere = last.equals(newStops.get(0));
            if (goesOnThere) {
                newStops.remove(0);
            } else {
                newStops.add(0, here);
            }
        }
        route = route.changed(new Route.Change(position, heading, anchor), newStops, cornerLength(), track::snaps);
        stopFollowingKey();
        return true;
    }

    private static Stop firstSomewhereElse(Stop here, List<Stop> after) {
        Stop previous = here;
        for (Stop stop : after) {
            if (!Step.isSameSpot(previous, stop)) return stop;
            previous = stop;
        }
        return null;
    }

    /** From this stop on it goes differently. */
    void changeRoute(int anchor, List<Stop> after, Track track) {
        route = route.changed(new Route.Change(position, heading, anchor), after, route.cornerLength(), track::snaps);
    }

    // endregion
}
