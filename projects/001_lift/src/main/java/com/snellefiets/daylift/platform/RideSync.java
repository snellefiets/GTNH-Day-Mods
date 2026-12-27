package com.snellefiets.daylift.platform;

import net.minecraft.entity.player.EntityPlayerMP;

import com.snellefiets.daylift.network.RidePacket;
import com.snellefiets.daylift.ride.Journey;
import com.snellefiets.daylift.ride.RideStatus;
import com.snellefiets.daylift.ride.Route;

/** Tells everyone who sees a platform what they need to calculate its way by themselves. Only on the server. */
final class RideSync {

    /** There are at most this many ticks between two packets as long as it is moving. */
    private static final int INTERVAL = 3;

    private final EntityPlatform platform;
    private final Ride ride;
    private Route sentRoute;
    private RideStatus sent;

    RideSync(EntityPlatform platform, Ride ride) {
        this.platform = platform;
        this.ride = ride;
    }

    /** Every tick, and right after something important. Only sends if something has changed. */
    void sync() {
        Route route = ride.journey()
            .route();
        RideStatus status = status();
        boolean isNewRoute = route != sentRoute;
        boolean isPositionDue = !ride.isStanding() && platform.ticksExisted % INTERVAL == 0;
        if (!isPositionDue && !isNewRoute && status.isSameExceptPosition(sent)) return;
        sentRoute = route;
        sent = status;
        new RidePacket(platform.getEntityId(), isNewRoute ? route : null, status).sendToAllWatching(platform);
    }

    /** This player sees it from now on. */
    void showTo(EntityPlayerMP player) {
        Route route = ride.journey()
            .route();
        new RidePacket(platform.getEntityId(), route, status()).sendTo(player);
    }

    private RideStatus status() {
        Journey journey = ride.journey();
        RiderControl control = ride.control();
        RideStatus.Motion motion = new RideStatus.Motion(
            journey.position(),
            journey.target(),
            journey.start(),
            ride.drive()
                .shownSpeed());
        return new RideStatus(motion, control.reports(), control.leading());
    }
}
