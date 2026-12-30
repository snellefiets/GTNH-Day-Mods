package com.snellefiets.daylift.ride;

import java.util.ArrayList;
import java.util.List;

import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.Track;

/** Leads the platform where the keys of the rider point. Works without a world. */
public final class KeyDriver {

    private final Journey journey;
    private final Keys keys = new Keys();
    /** Does the view of the rider turn along at wall corners? Everyone decides that for themselves. */
    private boolean turnsAlong;
    /** Where it goes without a key, null if the keys lead. */
    private StopPoint destination;

    public KeyDriver(Journey journey) {
        this.journey = journey;
    }

    // region Keys

    /** @return true if a key was newly pressed */
    public boolean report(RiderInput input) {
        turnsAlong = input.turnsAlong;
        return keys.report(input.keys, input.yaw, journey.viewTurn());
    }

    public boolean isAnyPressed() {
        return keys.isAnyPressed();
    }

    /** The key it follows right now, or null. */
    public Key leading() {
        return keys.leading();
    }

    /** It does not follow a key anymore, but those that are held still count. */
    public void stopFollowing() {
        keys.drivesWith(null);
        journey.stopFollowingKey();
        destination = null;
    }

    /** What is still pressed only counts again once it is pressed anew. */
    public void forgetKeys() {
        keys.forget();
    }

    /** There is a new rider. */
    public void releaseAll() {
        keys.releaseAll();
    }

    /** If it has just gone around the junction with the queued key, that one is leading now. */
    public void checkTurn() {
        if (!journey.hasReachedTurn()) return;
        journey.doNotTurn();
        keys.turnWithQueued();
    }

    private float yaw(Keys.Press press, double viewTurn) {
        return turnsAlong ? press.yawAt(viewTurn) : press.yaw;
    }

    // endregion
    // region Heading for a stop

    /**
     * From now on it drives this route. What is held right now does not count.
     *
     * @return the place on the route where it goes to
     */
    public double headFor(StopPoint stopPoint, RouteFinder.FoundRoute found, Track track) {
        forgetKeys();
        stopFollowing();
        double target = journey.take(found, track);
        journey.startHere();
        destination = stopPoint;
        return target;
    }

    /** The stop that it drives to without a key, null if there is none. */
    public StopPoint destination() {
        return destination;
    }

    /**
     * Does a report of the keys change the running ride? On the way to a stop only a newly pressed key does, letting go
     * means nothing there.
     */
    public boolean changesRide(boolean isKeyNew) {
        return isKeyNew || destination == null;
    }

    // endregion
    // region Setting off

    /** @return false if none of the pressed keys leads anywhere */
    public boolean setOff(Track track, RouteFinder.Free free) {
        RouteFinder finder = new RouteFinder(track, free);
        for (Keys.Press press : keys.newestFirst()) {
            boolean drives = journey.standsAtStop() ? fromStandstill(track, finder, press) : underway(finder, press);
            if (!drives) continue;
            keys.drivesWith(press.key);
            // Only now it is clear which key is leading and which one is queued
            replan(track, free);
            journey.startHere();
            return true;
        }
        return false;
    }

    private boolean fromStandstill(Track track, RouteFinder finder, Keys.Press press) {
        Route route = journey.route();
        Stop here = route.stop(route.front(journey.position()));
        for (RouteFinder.Departure departure : finder.departures(here, press.key, yaw(press, journey.viewTurn()))) {
            RouteFinder.KeyRoute keyRoute = finder.follow(departure.stop, departure.direction);
            List<Stop> after = new ArrayList<>(keyRoute.stops);
            if (!departure.stop.equals(here)) after.add(0, departure.stop);
            if (!journey.takeRoute(here, after, track)) continue;
            journey.followKey(keyRoute.open);
            journey.aimAtEnd();
            return true;
        }
        return false;
    }

    /** In the middle of a step, for example while coasting: forwards or back? */
    private boolean underway(RouteFinder finder, Keys.Press press) {
        Route route = journey.route();
        double position = journey.position();
        float yaw = yaw(press, journey.viewTurn());
        for (int heading : new int[] { journey.heading(), -journey.heading() }) {
            StopPoint from = route.stop(route.foremost(position, -heading)).point;
            StopPoint to = route.stop(route.foremost(position, heading)).point;
            if (finder.direction(from, press.key, yaw) != Step.direction(from, to)) continue;
            journey.aimAt(route.position(route.foremost(position, heading)));
            return true;
        }
        return false;
    }

    // endregion

    /** Recalculates everything that lies behind the next stop. */
    public void replan(Track track, RouteFinder.Free free) {
        Route route = journey.route();
        int anchor = route.next(journey.position(), journey.heading());
        if (anchor < 0) return;
        Stop there = route.stop(anchor);
        ForgeDirection direction = Step.arrival(route.stop(anchor - journey.heading()).point, there.point);
        RouteFinder finder = new RouteFinder(track, free);
        RouteFinder.KeyRoute keyRoute = finder.follow(there, direction, queued(finder, anchor));
        journey.doNotTurn();
        if (keyRoute.turnAfter != RouteFinder.KeyRoute.NO_TURN) {
            journey.turnAfter(anchor, length(there, keyRoute.stops.subList(0, keyRoute.turnAfter)));
        }
        journey.followKey(keyRoute.open);
        journey.changeRoute(anchor, keyRoute.stops, track);
        journey.aimAtEnd();
    }

    /** @param anchor from this stop on the queued key counts */
    private RouteFinder.Queued queued(RouteFinder finder, int anchor) {
        Keys.Press second = keys.queued();
        if (second == null) return (junction, turnedSince) -> null;
        Route route = journey.route();
        double viewTurn = route.viewTurn(route.position(anchor));
        return (junction, turnedSince) -> finder.direction(junction, second.key, yaw(second, viewTurn + turnedSince));
    }

    private double length(Stop from, List<Stop> after) {
        double length = 0;
        Stop previous = from;
        for (Stop stop : after) {
            length += Step.length(
                previous,
                stop,
                journey.route()
                    .cornerLength());
            previous = stop;
        }
        return length;
    }
}
