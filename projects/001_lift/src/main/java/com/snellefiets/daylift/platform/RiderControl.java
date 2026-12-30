package com.snellefiets.daylift.platform;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;

import com.snellefiets.daylift.ride.Journey;
import com.snellefiets.daylift.ride.Key;
import com.snellefiets.daylift.ride.KeyDriver;
import com.snellefiets.daylift.ride.RiderInput;
import com.snellefiets.daylift.ride.RouteFinder;
import com.snellefiets.daylift.ride.State;
import com.snellefiets.daylift.structure.Finding;
import com.snellefiets.daylift.structure.StructureChecker;
import com.snellefiets.daylift.structure.StructureReport;
import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackMap;

/** The rider of a platform and what they want. Only on the server. */
final class RiderControl {

    /** The rider may be this far away from the platform. Further means: they were teleported. */
    private static final double RIDING_DISTANCE = 2.0;

    private final EntityPlatform platform;
    private final Ride ride;
    private final Journey journey;
    private final KeyDriver driver;

    private EntityPlayerMP rider;
    private boolean shift;
    /** The rider has pressed Shift while coasting and dismounts as soon as it stands still. */
    private boolean dismountsSoon;
    /**
     * The rider has reported keys this often. From this their client can tell that a target is already the answer to
     * it.
     */
    private int reports;
    /** The structure has been complete once since the rider mounted. */
    private boolean ready;

    RiderControl(EntityPlatform platform, Ride ride) {
        this.platform = platform;
        this.ride = ride;
        journey = ride.journey();
        driver = new KeyDriver(journey);
    }

    byte reports() {
        return (byte) reports;
    }

    /** The key it follows right now, or null. */
    Key leading() {
        return driver.leading();
    }

    /** The stop that it drives to without a key, null if there is none. */
    StopPoint destination() {
        return driver.destination();
    }

    /** A ride to a button without keys. Whether it works has been checked by {@link Calling}. */
    void carry(StopPoint button, RouteFinder.FoundRoute found, Track track) {
        // They may have got on in this very tick
        checkRider();
        dismountsSoon = false;
        ride.creeping()
            .beginCheckedRide();
        ride.drive()
            .stopWaiting();
        ride.changeTo(State.DRIVING, driver.headFor(button, found, track));
        ride.sync()
            .sync();
    }

    // region Mounting and dismounting

    /** Every tick: is the rider still the same one? */
    void checkRider() {
        Entity passenger = platform.riddenByEntity;
        if (passenger == rider && (rider == null || isStillThere())) return;
        dismountsSoon = false;
        if (rider != null) {
            // Died, teleported or in another world
            if (passenger == rider) Dismount.detach(platform, rider);
            rider = null;
            ride.stop();
        } else if (passenger instanceof EntityPlayerMP player) {
            ride.interruptCall();
            rider = player;
            driver.releaseAll();
            shift = false;
            checkStructure();
        }
    }

    private boolean isStillThere() {
        return rider.isEntityAlive() && rider.worldObj == platform.worldObj
            && rider.getDistanceSqToEntity(platform) <= RIDING_DISTANCE * RIDING_DISTANCE;
    }

    /** If something is missing, the rider learns about it in the chat. */
    private void checkStructure() {
        ready = false;
        Track track = TrackMap.of(platform.worldObj)
            .searchAgain(ride.lastStop().rail);
        if (track == null) return;
        StructureReport report = StructureChecker.check(platform.worldObj, track);
        boolean hasButton = !track.buttons()
            .isEmpty();
        if (!hasButton) report.add(Finding.NO_BUTTON);
        report.tell(rider);
        ready = report.isReady();
    }

    void dismountIfWanted() {
        if (!dismountsSoon || !ride.isStanding()) return;
        dismountsSoon = false;
        Dismount.besideIt(platform, rider);
    }

    // endregion
    // region Keys

    /** The rider has pressed or released something. */
    void steer(EntityPlayerMP player, RiderInput input) {
        if (player != rider) return;
        reports++;
        boolean shiftPressed = input.keys.shift && !shift;
        shift = input.keys.shift;
        boolean newKey = driver.report(input);
        if (shiftPressed) {
            wantsToDismount(input.seen);
            return;
        }
        if (newKey) dismountsSoon = false;
        if (ride.state() == State.DRIVING && driver.changesRide(newKey)) adjustRoute(input.seen);
        if (newKey) tellWhyItStays();
        // Not only in the next tick: when the game hangs for a moment, the release arrives in this one too
        boolean mayStart = ride.state() != State.DRIVING && ride.state() != State.CALLED;
        if (mayStart && driver.isAnyPressed()) setOff();
    }

    private void wantsToDismount(double seen) {
        // A key that is still pressed does not count anymore afterwards
        driver.forgetKeys();
        if (ride.isStanding()) {
            Dismount.besideIt(platform, rider);
            return;
        }
        double before = journey.target();
        ride.coast(seen);
        // If it stops there right away anyway, the rider wants to get off
        dismountsSoon = journey.target() == before;
    }

    private void adjustRoute(double seen) {
        if (driver.leading() == null) {
            ride.coast(seen);
        } else {
            replan();
        }
    }

    private void tellWhyItStays() {
        if (!ready) {
            checkStructure();
        } else if (platform.plate()
            .hasSecondPlayer()) {
                rider.addChatComponentMessage(new ChatComponentTranslation(Finding.OCCUPIED.langKey()));
            }
    }

    void forgetKeys() {
        driver.forgetKeys();
    }

    void stopFollowingKey() {
        driver.stopFollowing();
    }

    // endregion
    // region Following a key

    /** As long as the rider holds a key, it tries every tick. */
    void tryToSetOff() {
        boolean mayStart = ride.isStanding() || ride.state() == State.SINKING;
        if (mayStart && driver.isAnyPressed()) setOff();
    }

    private void setOff() {
        Track track = ride.track();
        // They would fall behind when it sets off
        boolean hasSecondPlayer = platform.plate()
            .hasSecondPlayer();
        if (track == null || !ready || hasSecondPlayer) return;
        boolean hasSteam = ride.creeping()
            .hasSteam(platform.ticksExisted, track);
        if (hasSteam && driver.setOff(track, ride::isFree)) ride.startDriving();
    }

    /** After every step: is it already around the junction? */
    void checkTurn() {
        driver.checkTurn();
    }

    void replan() {
        Track track = ride.track();
        if (track != null) driver.replan(track, ride::isFree);
    }

    // endregion
}
