package com.snellefiets.daylift.platform;

import java.util.Collections;
import java.util.List;

import net.minecraft.world.World;

import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylift.ride.Journey;
import com.snellefiets.daylift.ride.RideRules;
import com.snellefiets.daylift.ride.RouteFinder;
import com.snellefiets.daylift.ride.State;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackMap;

/**
 * Pays the steam for a ride. Without steam the platform creeps to where one can get off, slowly and free of charge.
 * Only on the server.
 */
final class Creeping {

    private final World world;
    private final Ride ride;
    private final Journey journey;
    private final SteamSupply steam = new SteamSupply(this::loadedPowerUnits);
    /** It cannot creep any further down. */
    private boolean atLowest;

    Creeping(World world, Ride ride, Journey journey) {
        this.world = world;
        this.ride = ride;
        this.journey = journey;
    }

    private List<IPowerUnit> loadedPowerUnits() {
        Track track = ride.track();
        return track == null ? Collections.emptyList()
            : TrackMap.of(world)
                .loadedPowerUnits(track);
    }

    /** A new ride to a button begins, and somebody has checked that there is enough steam. */
    void beginCheckedRide() {
        steam.startAnew();
        atLowest = false;
    }

    /** It has steam again and leaves the place that it has crept to. */
    void beginDriving() {
        atLowest = false;
    }

    /** @return false if the steam has just run out. From here on it creeps */
    boolean payForStep() {
        if (ride.state() == State.SINKING || steam.pay()) return true;
        Track track = ride.track();
        if (track != null) creep(track);
        return false;
    }

    /** @return false if there is not enough to set off. Then it creeps */
    boolean hasSteam(int tick, Track track) {
        if (steam.hasRunOut()) steam.checkAgain(tick);
        if (!steam.hasRunOut()) return true;
        if (ride.isStanding() && !atLowest) creep(track);
        return false;
    }

    void creep(Track track) {
        RouteFinder.FoundRoute found = journey.findWayDown(new RouteFinder(track, ride::isFree));
        atLowest = found == null || found.length <= RideRules.TOLERANCE;
        ride.changeTo(State.SINKING, found == null ? journey.stopBehind() : journey.take(found, track));
    }
}
