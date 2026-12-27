package com.snellefiets.daylift.platform;

import java.util.List;

import com.snellefiets.daylift.ride.Journey;
import com.snellefiets.daylift.ride.State;
import com.snellefiets.daylift.ride.Stop;

/** Holds a platform on its rails. Only on the server. */
final class Grip {

    private final EntityPlatform platform;
    private final Ride ride;
    private final Journey journey;

    Grip(EntityPlatform platform, Ride ride, Journey journey) {
        this.platform = platform;
        this.ride = ride;
        this.journey = journey;
    }

    /** Are the rails it hangs on right now still there? What is not loaded counts as there. */
    boolean isHeld() {
        List<Stop> stops = journey.stopsHere();
        if (journey.standsAtStop()) {
            return stops.stream()
                .anyMatch(this::isRailThere);
        }
        return Lane.isConnected(platform.worldObj, stops.get(0).point, stops.get(1).point);
    }

    /** At the foot of a wall there are two rails, one of them is enough. If its own one is gone, it takes the other. */
    void reattach() {
        if (!journey.standsAtStop() || isRailThere(journey.lastStop())) return;
        for (Stop stop : journey.stopsHere()) {
            if (!isRailThere(stop)) continue;
            if (!ride.isStanding()) ride.changeTo(State.STANDING, journey.position());
            journey.attach(stop);
            return;
        }
    }

    private boolean isRailThere(Stop stop) {
        return Lane.isRailThere(platform.worldObj, stop.point);
    }
}
