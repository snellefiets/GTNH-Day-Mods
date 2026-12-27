package com.snellefiets.daylift.platform;

import net.minecraft.entity.Entity;

import com.snellefiets.daylift.DayLift;
import com.snellefiets.daylift.DayLiftConfig;
import com.snellefiets.daylift.ride.Pose;
import com.snellefiets.daylift.ride.Prediction;

/** What a client does with a platform: it moves it by itself and turns the rider along. */
public final class ShownRide {

    private final EntityPlatform platform;
    private final Prediction prediction = new Prediction();
    private boolean onWall = true;
    /** It has turned by this much together with the rider in this tick. */
    private float turnedAlong;

    ShownRide(EntityPlatform platform) {
        this.platform = platform;
    }

    public Prediction prediction() {
        return prediction;
    }

    /** Before that only the position from the server counts. */
    boolean isKnown() {
        return prediction.isKnown();
    }

    /** Are the claws gripping a rail in the wall right now? */
    public boolean isOnWall() {
        return onWall;
    }

    void tick() {
        if (!prediction.isKnown()) return;
        Entity rider = platform.riddenByEntity;
        turnedAlong = prediction.tick(rider != null, rider == null ? 0 : rider.rotationYaw);
        Pose pose = prediction.pose();
        onWall = pose.onWall;
        platform.setPose(pose);
    }

    /** Everyone only turns themselves. The server tells where others are looking. */
    void turnRider() {
        Entity rider = platform.riddenByEntity;
        if (rider == DayLift.proxy.clientPlayer() && DayLiftConfig.Ride.turnView) rider.rotationYaw += turnedAlong;
        turnedAlong = 0;
    }
}
