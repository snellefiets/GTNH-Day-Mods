package com.snellefiets.daylift.platform;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

import com.snellefiets.daylift.ride.Journey;
import com.snellefiets.daylift.ride.RouteFinder;
import com.snellefiets.daylift.ride.SavedRide;
import com.snellefiets.daylift.ride.State;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackMap;
import com.snellefiets.daylift.track.TrackPowerUnit;

/**
 * What a platform is doing, only on the server. Everything is route, target and speed: driving, coasting, creeping and
 * calling only differ in who decides the route and how fast it goes. The client knows all three and calculates the
 * movement by itself.
 */
public final class Ride {

    private final EntityPlatform platform;
    private final Journey journey = new Journey();
    private final ChunkTickets chunkTickets;
    private final Grip grip;
    private final RiderControl control;
    private final CalledRide call;
    private final Creeping creeping;
    private final Drive drive;
    private final RideSync sync;

    private State state = State.STANDING;
    /** Its rail is loaded and has been looked at. */
    private boolean hasBegun;
    /** It was on its way empty when the world was saved. */
    private boolean stillOnTheWay;

    Ride(EntityPlatform platform) {
        this.platform = platform;
        chunkTickets = new ChunkTickets(platform);
        grip = new Grip(platform, this, journey);
        control = new RiderControl(platform, this);
        call = new CalledRide(platform.worldObj, this, journey);
        creeping = new Creeping(platform.worldObj, this, journey);
        drive = new Drive(platform, this);
        sync = new RideSync(platform, this);
    }

    // region Every tick

    void tick() {
        if (!hasBegun) begin();
        if (hasBegun && !platform.isDead) continueRide();
    }

    /** The first tick after loading. The chunk of the rail can come later than that of the platform. */
    private void begin() {
        chunkTickets.tickUnderway();
        if (!Lane.isLoaded(platform.worldObj, lastStop())) return;
        hasBegun = true;
        platform.setPose(journey.pose());
        checkRail();
    }

    /** If the rail it hangs on is gone, it drops as an item. */
    void checkRail() {
        if (!hasBegun) return;
        if (grip.isHeld()) {
            grip.reattach();
        } else {
            platform.dropOut();
        }
    }

    /** If it stands around empty, nothing happens here. */
    private void continueRide() {
        if (stillOnTheWay) continueAfterLoading();
        control.checkRider();
        control.tryToSetOff();
        if (isStanding()) {
            chunkTickets.tickStanding();
        } else {
            chunkTickets.tickUnderway();
            drive.tick();
        }
        control.dismountIfWanted();
        sync.sync();
    }

    private void continueAfterLoading() {
        stillOnTheWay = false;
        Track track = map().searchAgain(lastStop().rail);
        if (track == null) return;
        if (call.button() == null) {
            creeping.creep(track);
        } else {
            call.continueAfterLoading(track);
        }
    }

    /** It has moved as far as it can in this tick. */
    void afterStep() {
        control.checkTurn();
        if (journey.hasArrived()) {
            changeTo(State.STANDING, journey.target());
        } else if (journey.needsMoreRoute()) {
            control.replan();
        }
    }

    // endregion
    // region Changing what it does

    /** The only way to a new state. */
    void changeTo(State newState, double newTarget) {
        if (state == State.CALLED && newState != State.CALLED) call.end();
        if (newState != State.DRIVING) control.stopFollowingKey();
        state = newState;
        journey.aimAt(newTarget);
        if (!isStanding()) requestChunks();
    }

    /** The route already leads where the key points. */
    void startDriving() {
        changeTo(State.DRIVING, journey.target());
        creeping.beginDriving();
        // Whatever stood in the way last time, the first step looks again
        drive.stopWaiting();
    }

    /**
     * The rider does not want to go on.
     *
     * @param seen where they see the platform right now
     */
    void coast(double seen) {
        State next = state == State.SINKING ? State.SINKING : State.COASTING;
        if (drive.isWaiting()) {
            changeTo(next, journey.wayBack());
        } else if (state == State.SINKING) {
            changeTo(next, journey.nextStop(seen));
        } else if (state == State.DRIVING) {
            changeTo(next, journey.stopAfterRelease(seen));
        }
    }

    /** A call is a ride with a fixed route. Whether it works has been checked by {@link Calling}. */
    void call(StopPoint button, RouteFinder.FoundRoute found, Track track) {
        stillOnTheWay = false;
        creeping.beginCheckedRide();
        // The button of the last call goes out
        if (isCalled()) changeTo(State.COASTING, journey.target());
        call.begin(button);
        changeTo(State.CALLED, journey.take(found, track));
    }

    /** If a player touches the empty platform during a call, it stops. Otherwise they would fall behind. */
    void touched(EntityPlayerMP player) {
        if (isCalled() && Lane.isLanding(platform, journey.pose(), player)) interruptCall();
    }

    void interruptCall() {
        if (isCalled()) changeTo(State.COASTING, journey.stopAhead());
    }

    /**
     * On the way something blocks the lane. A ride to a button takes another route if there is one. All others stop
     * flush in front of it.
     *
     * @param lastFree the last place where it can stand
     * @return false if it stays here in this tick
     */
    boolean obstacleAfter(double lastFree) {
        StopPoint button = isCalled() ? call.button() : control.destination();
        if (button != null && call.takeOtherRoute(button, state)) return false;
        changeTo(isCalled() ? State.COASTING : state, lastFree);
        return true;
    }

    /** Flush at the last stop at once, vertically at the lower one. */
    void stop() {
        journey.moveTo(journey.stopBehind());
        changeTo(State.STANDING, journey.position());
        control.forgetKeys();
        drive.stopWaiting();
        platform.setPose(journey.pose());
        sync.sync();
    }

    /** The platform disappears. A rider stays where they are and falls. */
    void end() {
        if (!isStanding()) changeTo(State.STANDING, journey.target());
        chunkTickets.release();
        if (platform.riddenByEntity instanceof EntityPlayerMP player) Dismount.onThePlate(platform, player);
    }

    // endregion
    // region Queries

    private TrackMap map() {
        return TrackMap.of(platform.worldObj);
    }

    /** The track it hangs on, or null if the rail behind it is missing. */
    public Track track() {
        return map().at(lastStop().rail);
    }

    boolean isFree(StopPoint from, StopPoint to) {
        return Lane.isFree(platform.worldObj, from, to);
    }

    /** The last stop point where it was. */
    public StopPoint lastStop() {
        return journey.lastStop().point;
    }

    public boolean standsAt(StopPoint stopPoint) {
        // In an inner corner it stands in front of both rails at once
        return isStanding() && stopPoint.inFront()
            .equals(lastStop().inFront());
    }

    public State state() {
        return state;
    }

    boolean isStanding() {
        return state == State.STANDING;
    }

    boolean isCalled() {
        return state == State.CALLED;
    }

    boolean isCalledTo(StopPoint stopPoint) {
        return stopPoint.equals(call.button());
    }

    CalledRide call() {
        return call;
    }

    Creeping creeping() {
        return creeping;
    }

    RideSync sync() {
        return sync;
    }

    RiderControl control() {
        return control;
    }

    Drive drive() {
        return drive;
    }

    public Journey journey() {
        return journey;
    }

    ChunkTickets chunkTickets() {
        return chunkTickets;
    }

    private void requestChunks() {
        if (chunkTickets.isActive()) return;
        Track track = track();
        if (track == null) return;
        List<BlockPos> positions = new ArrayList<>();
        for (TrackPowerUnit powerUnit : map().powerUnits(track)) positions.add(powerUnit.pos);
        chunkTickets.require(positions);
    }

    // endregion
    // region Saving

    void write(NBTTagCompound nbt) {
        new SavedRide(state, journey.lastStop(), call.button()).write(nbt);
    }

    void read(NBTTagCompound nbt) {
        SavedRide saved = SavedRide.read(nbt, platform.pos());
        journey.attach(saved.lastStop);
        call.readButton(saved.calledTo);
        stillOnTheWay = saved.wasOnTheWayEmpty();
    }

    // endregion
}
