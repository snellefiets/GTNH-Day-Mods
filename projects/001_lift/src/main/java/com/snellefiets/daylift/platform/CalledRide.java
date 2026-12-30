package com.snellefiets.daylift.platform;

import java.util.Set;

import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.snellefiets.daylib.api.SavedChunks;
import com.snellefiets.daylift.ride.Journey;
import com.snellefiets.daylift.ride.RouteFinder;
import com.snellefiets.daylift.ride.State;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.ButtonLight;
import com.snellefiets.daylift.track.Chunks;
import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackMap;
import com.snellefiets.daylift.track.TrackPowerUnit;

/**
 * A call is a ride with a fixed route and without a rider. Whether it works has been checked by {@link Calling}. As
 * long as it is on its way, its button is lit.
 */
final class CalledRide {

    private final World world;
    private final Ride ride;
    private final Journey journey;
    /** The stop point of the button, null if nobody has called. */
    private StopPoint button;

    CalledRide(World world, Ride ride, Journey journey) {
        this.world = world;
        this.ride = ride;
        this.journey = journey;
    }

    /** Only remembers it, {@link #continueAfterLoading} decides what becomes of it. */
    void readButton(StopPoint saved) {
        button = saved;
    }

    StopPoint button() {
        return button;
    }

    void begin(StopPoint to) {
        button = to;
        ButtonLight.turnOn(world, to.rail);
    }

    void end() {
        ButtonLight.turnOff(world, button.rail);
        button = null;
    }

    // region Finding a way

    /** The fastest free route to this stop point, null if there is none. */
    RouteFinder.FoundRoute findRoute(Track track, StopPoint to, RouteFinder.Free free) {
        return journey.findRoute(new RouteFinder(track, free), to);
    }

    /**
     * From now on everything stays loaded that it needs on this route.
     *
     * @return false if Forge does not allow it and nobody else keeps it loaded. It would get stuck on the way
     */
    boolean canDrive(RouteFinder.FoundRoute found, Track track) {
        Set<BlockPos> positions = found.positions();
        for (TrackPowerUnit powerUnit : map().powerUnits(track)) positions.add(powerUnit.pos);
        return ride.chunkTickets()
            .tryRequire(positions)
            || Chunks.of(positions)
                .stream()
                .allMatch(chunk -> SavedChunks.staysLoaded((WorldServer) world, chunk));
    }

    private TrackMap map() {
        return TrackMap.of(world);
    }

    // endregion
    // region On the way

    /**
     * Something is in the way, of a call or of a ride with its rider to a button.
     *
     * @return false if there is no other route
     */
    boolean takeOtherRoute(StopPoint to, State state) {
        Track track = map().searchAgain(ride.lastStop().rail);
        if (track == null || !track.has(to)) return false;
        RouteFinder.FoundRoute found = findRoute(track, to, ride::isFree);
        if (found == null || !canDrive(found, track)) return false;
        ride.changeTo(state, journey.take(found, track));
        return true;
    }

    /** The world was saved while it was on its way. */
    void continueAfterLoading(Track track) {
        StopPoint to = button;
        RouteFinder.FoundRoute found = track.has(to) ? findRoute(track, to, ride::isFree) : null;
        if (found == null || !canDrive(found, track)) {
            end();
        } else {
            ride.call(to, found, track);
        }
    }

    // endregion
}
