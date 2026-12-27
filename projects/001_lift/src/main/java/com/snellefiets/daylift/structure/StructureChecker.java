package com.snellefiets.daylift.structure;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.World;

import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.ITrackPlatform;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackMap;
import com.snellefiets.daylift.track.WorldView;

/**
 * Checks in the world whether a lift is complete. Display, getting on and calling all use the same check, so the same
 * is shown everywhere. Only on the server.
 */
public final class StructureChecker {

    private StructureChecker() {}

    public static StructureReport check(World world, Track track) {
        TrackMap map = TrackMap.of(world);
        List<BlockPos> occupied = new ArrayList<>();
        for (BlockPos pos : track.lane()) if (!WorldView.isFree(world, pos)) occupied.add(pos);
        int platforms = map.platforms()
            .count(track);
        return StructureReport.evaluate(track.length(), platforms, map.powerUnits(track), occupied);
    }

    /** For the button: if the structure is complete, it says whether the platform is free right now. */
    public static StructureReport checkForButton(World world, Track track) {
        StructureReport report = check(world, track);
        if (!report.isReady()) return report;
        List<ITrackPlatform> platforms = TrackMap.of(world)
            .platforms()
            .loaded(track);
        for (ITrackPlatform platform : platforms) report.addUse(platform.isOccupied(), platform.isCalled());
        return report;
    }
}
