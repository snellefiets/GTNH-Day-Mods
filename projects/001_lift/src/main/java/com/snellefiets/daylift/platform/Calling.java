package com.snellefiets.daylift.platform;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

import com.snellefiets.daylift.ride.RideRules;
import com.snellefiets.daylift.ride.RouteFinder;
import com.snellefiets.daylift.structure.Finding;
import com.snellefiets.daylift.structure.StructureChecker;
import com.snellefiets.daylift.structure.StructureReport;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.Chunks;
import com.snellefiets.daylift.track.ITrackPlatform;
import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackMap;
import com.snellefiets.daylift.track.TrackPowerUnit;

/**
 * Sends a platform to a button, pressed or asked for by its rider: load everything needed, check, report, send it off.
 * Only on the server.
 */
public final class Calling {

    /** A new route is searched for this often if loading shows that one is blocked. */
    private static final int ATTEMPTS = 8;

    /** Looks for the block that is in the way on a step. */
    interface Obstacles {

        /** @return null if everything is free */
        BlockPos between(StopPoint from, StopPoint to);
    }

    private final World world;
    private final StopPoint button;
    private final Track track;
    private final TrackMap map;
    private final Chunks temporaryChunks;

    private Calling(World world, StopPoint button, Track track) {
        this.world = world;
        this.button = button;
        this.track = track;
        map = TrackMap.of(world);
        temporaryChunks = new Chunks(world);
    }

    /** @param button the stop point in front of the rail with button */
    public static void call(World world, StopPoint button, EntityPlayer player) {
        Track track = TrackMap.of(world)
            .searchAgain(button.rail);
        if (track == null) return;
        Calling calling = new Calling(world, button, track);
        calling.checkAndCall(player);
        // What the ride needs is now held by its chunk ticket
        calling.temporaryChunks.release();
    }

    /**
     * The rider of a platform wants to go to this button. The same rules hold as for a call.
     *
     * @return null if it is on its way or already there, otherwise why not
     */
    public static IChatComponent carry(EntityPlayerMP rider, StopPoint button) {
        if (!(rider.ridingEntity instanceof EntityPlatform platform)) return refusal(Finding.NOT_ON_PLATFORM);
        World world = platform.worldObj;
        Ride ride = platform.ride();
        Track track = TrackMap.of(world)
            .searchAgain(button.rail);
        boolean isButtonThere = track != null && track.buttons()
            .contains(button);
        if (!isButtonThere) return refusal(Finding.NO_BUTTON);
        if (!track.has(ride.lastStop())) return refusal(Finding.NOT_ON_PLATFORM);
        if (ride.standsAt(button)) return null;
        Calling calling = new Calling(world, button, track);
        IChatComponent reason = calling.checkAndCarry(platform);
        calling.temporaryChunks.release();
        return reason;
    }

    private static IChatComponent refusal(Finding finding) {
        return new ChatComponentTranslation(finding.langKey());
    }

    private void checkAndCall(EntityPlayer player) {
        fetchPlatforms();
        EntityPlatform platform = onlyPlatform();
        boolean isHereAlready = platform != null && platform.ride()
            .standsAt(button);
        if (isHereAlready) return;
        StructureReport report = checkStructure();
        if (platform != null) {
            if (platform.isOccupied()) report.add(Finding.OCCUPIED);
            tryToSend(
                platform,
                report,
                found -> platform.ride()
                    .call(button, found, track));
        }
        report.tell(player);
    }

    private IChatComponent checkAndCarry(EntityPlatform platform) {
        fetchPlatforms();
        StructureReport report = checkStructure();
        boolean isSecondPlayerThere = platform.plate()
            .hasSecondPlayer();
        if (isSecondPlayerThere) report.add(Finding.OCCUPIED);
        tryToSend(
            platform,
            report,
            found -> platform.ride()
                .control()
                .carry(button, found, track));
        return report.reason();
    }

    private void fetchPlatforms() {
        map.platforms()
            .fetch(track, temporaryChunks);
        map.cleanUpButtons(track);
    }

    private StructureReport checkStructure() {
        for (TrackPowerUnit powerUnit : map.powerUnits(track)) temporaryChunks.load(Chunks.of(powerUnit.pos));
        return StructureChecker.check(world, track);
    }

    private EntityPlatform onlyPlatform() {
        List<ITrackPlatform> platforms = map.platforms()
            .loaded(track);
        return platforms.size() == 1 && platforms.get(0) instanceof EntityPlatform platform ? platform : null;
    }

    /** What is in the way comes into the report. If there is nothing, it sets off. */
    private void tryToSend(EntityPlatform platform, StructureReport report, Consumer<RouteFinder.FoundRoute> setOff) {
        CalledRide call = platform.ride()
            .call();
        RouteFinder.FoundRoute found = freeRoute(call);
        if (found == null) {
            nameObstacle(call, report);
            return;
        }
        report.ignoreLane();
        long available = SteamSupply.available(map.loadedPowerUnits(track));
        report.checkSteam(liters(available), liters(SteamSupply.neededFor(found.length)));
        if (!report.isReady()) return;
        if (call.canDrive(found, track)) {
            setOff.accept(found);
        } else {
            report.add(Finding.TOO_FAR_AWAY);
        }
    }

    private static int liters(long eu) {
        return (int) eu * RideRules.LITERS_PER_EU;
    }

    // region Finding the way

    /**
     * The fastest route, around everything that is in the way. What is missing for it gets loaded and is really looked
     * at.
     */
    private RouteFinder.FoundRoute freeRoute(CalledRide call) {
        for (int i = 0; i < ATTEMPTS; i++) {
            RouteFinder.FoundRoute found = call.findRoute(track, button, (from, to) -> Lane.isFree(world, from, to));
            if (found == null || !loadMissing(found)) return found;
        }
        return null;
    }

    /** @return true if some of it was only loaded now */
    private boolean loadMissing(RouteFinder.FoundRoute found) {
        boolean anyLoaded = false;
        for (BlockPos pos : found.positions()) {
            if (!Chunks.isLoaded(world, pos)) anyLoaded |= temporaryChunks.load(Chunks.of(pos));
        }
        return anyLoaded;
    }

    /** There is no way around. What gets named is the first spot on the route that it would take otherwise. */
    private void nameObstacle(CalledRide call, StructureReport report) {
        RouteFinder.FoundRoute otherwise = call.findRoute(track, button, (from, to) -> true);
        BlockPos obstacle = otherwise == null ? null
            : firstObstacle(otherwise.stopPoints(), (from, to) -> Lane.obstacle(world, from, to));
        if (obstacle == null) {
            report.add(Finding.NO_WAY);
        } else {
            report.markBlocked(obstacle);
        }
    }

    /** @return null if everything is free */
    static BlockPos firstObstacle(List<StopPoint> way, Obstacles obstacles) {
        for (int i = 1; i < way.size(); i++) {
            BlockPos obstacle = obstacles.between(way.get(i - 1), way.get(i));
            if (obstacle != null) return obstacle;
        }
        return null;
    }

    // endregion
}
