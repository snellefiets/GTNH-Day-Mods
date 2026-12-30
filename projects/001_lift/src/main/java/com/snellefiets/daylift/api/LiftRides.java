package com.snellefiets.daylift.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

import com.snellefiets.daylift.platform.Calling;
import com.snellefiets.daylift.platform.EntityPlatform;
import com.snellefiets.daylift.structure.Finding;
import com.snellefiets.daylift.structure.StructureChecker;
import com.snellefiets.daylift.structure.StructureReport;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.ITrackPlatform;
import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackMap;

/**
 * Riding a lift without a keyboard. Calling the platform and getting on stay right clicks, on the button and on the
 * platform. Only on the server, call it from the server thread.
 */
public final class LiftRides {

    /** Farther than this no lift is looked for. */
    public static final int MAX_RADIUS = 64;

    /** What the platform of a lift is doing right now. */
    public enum Availability {
        FREE,
        /** A player stands on it, the one who asks counts too. */
        OCCUPIED,
        /** Empty on its way to a button. */
        MOVING,
        /** The button is gone or the lift misses something. */
        NOT_READY
    }

    private LiftRides() {}

    /**
     * @return all stops of every lift that has a button at most {@code radius} blocks away, each lift from bottom to
     *         top. Empty on the client
     */
    public static List<LiftStop> stopsNear(World world, int x, int y, int z, int radius) {
        if (world.isRemote) return Collections.emptyList();
        TrackMap map = TrackMap.of(world);
        List<LiftStop> found = new ArrayList<>();
        for (Track track : map.near(new BlockPos(x, y, z), Math.min(radius, MAX_RADIUS))) {
            found.addAll(stopsOf(world, track));
        }
        return found;
    }

    private static List<LiftStop> stopsOf(World world, Track track) {
        List<ITrackPlatform> platforms = TrackMap.of(world)
            .platforms()
            .loaded(track);
        ChunkPosition lift = lowestRail(track);
        List<StopPoint> buttons = track.buttons();
        buttons.sort(Comparator.comparingInt(button -> button.inFront().y));
        List<LiftStop> stops = new ArrayList<>();
        for (StopPoint button : buttons) {
            stops.add(new LiftStop(world, button, lift, isAnyAt(platforms, button)));
        }
        return stops;
    }

    private static ChunkPosition lowestRail(Track track) {
        Comparator<BlockPos> fromBelow = Comparator.<BlockPos>comparingInt(pos -> pos.y)
            .thenComparingInt(pos -> pos.x)
            .thenComparingInt(pos -> pos.z);
        return LiftStop.position(Collections.min(track.positions(), fromBelow));
    }

    private static boolean isAnyAt(List<ITrackPlatform> platforms, StopPoint button) {
        return platforms.stream()
            .anyMatch(
                platform -> platform instanceof EntityPlatform entity && entity.ride()
                    .standsAt(button));
    }

    /** What the platform of this lift is doing, seen from this stop. */
    public static Availability state(LiftStop stop) {
        StopPoint button = stopPoint(stop);
        Track track = TrackMap.of(stop.world)
            .at(button.rail);
        boolean isButtonThere = track != null && track.buttons()
            .contains(button);
        if (!isButtonThere) return Availability.NOT_READY;
        StructureReport report = StructureChecker.checkForButton(stop.world, track);
        if (report.has(Finding.OCCUPIED)) return Availability.OCCUPIED;
        if (report.has(Finding.MOVING)) return Availability.MOVING;
        return report.isReady() ? Availability.FREE : Availability.NOT_READY;
    }

    /**
     * Sends the platform with its rider to this stop. The same rules hold as for a call: complete structure, enough
     * steam, free way. A newly pressed key of the rider or Shift ends the ride.
     *
     * @param rider has to ride the platform of this lift
     * @return null if it is on its way or already there, otherwise why it does not go, ready for the chat
     */
    public static IChatComponent driveTo(EntityPlayer rider, LiftStop stop) {
        if (!(rider instanceof EntityPlayerMP player) || player.worldObj != stop.world) {
            return new ChatComponentTranslation(Finding.NOT_ON_PLATFORM.langKey());
        }
        return Calling.carry(player, stopPoint(stop));
    }

    private static StopPoint stopPoint(LiftStop stop) {
        BlockPos rail = new BlockPos(stop.rail.chunkPosX, stop.rail.chunkPosY, stop.rail.chunkPosZ);
        return new StopPoint(rail, stop.face);
    }
}
