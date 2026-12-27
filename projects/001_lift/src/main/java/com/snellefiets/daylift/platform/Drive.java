package com.snellefiets.daylift.platform;

import net.minecraft.world.World;

import com.snellefiets.daylift.DayLiftConfig;
import com.snellefiets.daylift.ride.Journey;
import com.snellefiets.daylift.ride.Pose;
import com.snellefiets.daylift.ride.RideRules;
import com.snellefiets.daylift.ride.Route;
import com.snellefiets.daylift.ride.State;
import com.snellefiets.daylift.track.StopPoint;

/** Moves a platform along its route, one step per tick. Only on the server. */
final class Drive {

    private final EntityPlatform platform;
    private final Ride ride;
    private final Journey journey;
    /** Step per tick. Stays as it is after stopping, so that the client shows the rest at the same speed. */
    private double speed = RideRules.perTick(DayLiftConfig.Ride.blocksPerSecond);
    /** For example because a creature is in the way. */
    private boolean waiting;

    Drive(EntityPlatform platform, Ride ride) {
        this.platform = platform;
        this.ride = ride;
        journey = ride.journey();
    }

    boolean isWaiting() {
        return waiting;
    }

    void stopWaiting() {
        waiting = false;
    }

    /** What the client gets to know. As long as it waits, it does not move there either. */
    float shownSpeed() {
        return (float) (waiting ? 0 : speed);
    }

    void tick() {
        boolean isSinking = ride.state() == State.SINKING;
        speed = RideRules
            .perTick(isSinking ? DayLiftConfig.Ride.sinkBlocksPerSecond : DayLiftConfig.Ride.blocksPerSecond);
        if (isMoving() && !lookAhead()) return;
        // Looking ahead may have found a nearer target
        if (isMoving() && !move()) return;
        ride.afterStep();
    }

    private boolean isMoving() {
        return journey.next(speed) != journey.position();
    }

    /**
     * Looks at every block that it will reach into with the next step.
     *
     * @return false if it stays here in this tick
     */
    private boolean lookAhead() {
        World world = platform.worldObj;
        Route route = journey.route();
        double next = journey.next(speed);
        int heading = next > journey.position() ? 1 : -1;
        int front = route.foremost(journey.position(), heading);
        int newFront = route.foremost(next, heading);
        waiting = !Lane.isLoaded(world, route.stop(front).point);
        for (; !waiting && front != newFront; front += heading) {
            StopPoint here = route.stop(front).point;
            StopPoint there = route.stop(front + heading).point;
            waiting = !Lane.isLoaded(world, there);
            if (!waiting && !Lane.isFree(world, here, there)) return ride.obstacleAfter(route.position(front));
        }
        return !waiting;
    }

    /** @return false if it stays here in this tick */
    private boolean move() {
        double next = journey.next(speed);
        Pose there = journey.poseAt(next);
        Lane.pushAside(platform, journey);
        waiting = Lane.isCreatureInTheWay(platform, journey.pose(), there);
        if (waiting) return false;
        boolean isPaid = ride.creeping()
            .payForStep();
        if (!isPaid) return false;
        journey.moveTo(next);
        platform.setPose(there);
        return true;
    }
}
