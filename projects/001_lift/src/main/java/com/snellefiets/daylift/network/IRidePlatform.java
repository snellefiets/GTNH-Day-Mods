package com.snellefiets.daylift.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.snellefiets.daylift.ride.RideStatus;
import com.snellefiets.daylift.ride.RiderInput;
import com.snellefiets.daylift.ride.Route;

/** An entity that somebody can ride along a track. */
public interface IRidePlatform {

    /** On the server: the rider has pressed or released something. */
    void steer(EntityPlayerMP player, RiderInput input);

    /** On the server: this player sees it from now on. */
    void showTo(EntityPlayerMP player);

    /**
     * On the client: news from the server.
     *
     * @param route null if it is still the same one
     */
    void receive(Route route, RideStatus status);
}
