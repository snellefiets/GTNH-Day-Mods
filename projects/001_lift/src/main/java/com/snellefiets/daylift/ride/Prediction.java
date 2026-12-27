package com.snellefiets.daylift.ride;

import com.snellefiets.daylift.DayLiftConfig;

/**
 * The ride the way the client shows it. It knows route, target and speed and keeps driving by itself. This way nothing
 * stutters, even if the server only sends a position now and then or one of the two sides runs slower.
 */
public final class Prediction {

    /** Null as long as the server has not sent anything yet. */
    private Route route;
    private RideStatus status;
    private double shown;
    /** Where it should be on the server right now. */
    private double atServer;

    /** The rider has released the key, and the server does not know it yet. */
    private boolean released;
    /** Then it stops here. */
    private double stopAt;
    private byte reportsThen;

    /** The cart is just turning on the floor towards the wall. */
    private boolean atFoot;
    /**
     * The rider turns along there. This is decided on the first tick, otherwise they would still turn away at the end.
     */
    private boolean turnsAlong;

    /** @param newRoute null if it is still the same one */
    public void receive(Route newRoute, RideStatus newStatus) {
        boolean first = route == null;
        if (first && newRoute == null) return;
        if (newRoute != null) route = newRoute;
        status = newStatus;
        atServer = status.motion.position;
        if (first || Math.abs(shown - atServer) > RideRules.MAX_LAG) shown = atServer;
    }

    public boolean isKnown() {
        return route != null;
    }

    /**
     * @param withRider is somebody riding along?
     * @param yaw       where the rider is looking
     * @return their view turns along by this much
     */
    public float tick(boolean withRider, float yaw) {
        released &= withRider && status.reports == reportsThen;
        double destination = released ? stopAt : status.motion.target;
        float speed = status.motion.speed;
        atServer = RideRules.step(atServer, destination, speed);
        double before = shown;
        shown = RideRules.catchUp(shown, atServer, destination, speed);
        // Only if the rider looks at the wall afterwards too. Otherwise they are already looking the right way
        if (!atFoot) turnsAlong = route.willFaceWall(before, shown, yaw);
        atFoot = route.turnsAtFoot(shown);
        return route.turnAlong(before, shown, turnsAlong);
    }

    public Pose pose() {
        return route.pose(shown);
    }

    /** The player sees it here right now. */
    public double position() {
        return shown;
    }

    /**
     * The own rider presses something else now. If the server will let the platform stop because of it, that already
     * happens here. It takes a few ticks until the server knows, much more if the game hangs. Otherwise it would go too
     * far on the screen and come back again.
     */
    public void keysChanged(PressedKeys before, PressedKeys now) {
        boolean shiftPressed = now.shift && !before.shift;
        if (shiftPressed || !isLeadingHeld(now)) release();
    }

    private boolean isLeadingHeld(PressedKeys keys) {
        Key leading = status.leading;
        return leading == Key.forward(keys.forward) || leading == Key.side(keys.side);
    }

    /** By the same rule as on the server, see {@link Journey#stopAfterRelease}. */
    private void release() {
        double target = status.motion.target;
        if (status.leading == null || released || target == shown) return;
        released = true;
        reportsThen = status.reports;
        int heading = target > shown ? 1 : -1;
        stopAt = route.stopAfterRelease(shown, status.motion.start, heading, DayLiftConfig.Ride.snapBlocks);
    }
}
