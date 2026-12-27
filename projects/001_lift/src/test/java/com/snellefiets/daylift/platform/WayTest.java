package com.snellefiets.daylift.platform;

import static com.snellefiets.daylift.track.TrackKit.stopPoint;
import static net.minecraftforge.common.util.ForgeDirection.EAST;
import static net.minecraftforge.common.util.ForgeDirection.NORTH;
import static net.minecraftforge.common.util.ForgeDirection.SOUTH;
import static net.minecraftforge.common.util.ForgeDirection.UNKNOWN;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static net.minecraftforge.common.util.ForgeDirection.WEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylift.ride.Journey;
import com.snellefiets.daylift.ride.Pose;
import com.snellefiets.daylift.ride.Stop;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.StopPoint;

/** Whoever stands in the way, what gets named there, and where the rider gets off. */
class WayTest {

    // region Pushing aside

    /** In front of the wall at z=0, x is the block. */
    private static Pose poseAt(int x) {
        Journey journey = new Journey();
        journey.attach(new Stop(stopPoint(x, 0, 0, UP), SOUTH));
        return journey.pose();
    }

    private static AxisAlignedBB personAt(double x, double z) {
        return AxisAlignedBB.getBoundingBox(x - 0.3, 1, z - 0.3, x + 0.3, 2.8, z + 0.3);
    }

    @Test
    void toTheNearerSideFirst() {
        List<Sidestep> ways = Sidestep.shortestFirst(poseAt(0), poseAt(1), personAt(1.5, 0.7));
        // Afterwards they stand 0.55 beside the middle of the lane, that is just out of the way
        assertEquals(0, ways.get(0).x);
        assertEquals(0.35, ways.get(0).z, 1.0E-9);
        assertEquals(0, ways.get(1).x);
        assertEquals(-0.75, ways.get(1).z, 1.0E-9);
    }

    /** Crosswise to the ride, never ahead of the platform. */
    @Test
    void alongTheOtherAxis() {
        Journey further = new Journey();
        further.attach(new Stop(stopPoint(0, 0, 1, UP), SOUTH));
        List<Sidestep> ways = Sidestep.shortestFirst(poseAt(0), further.pose(), personAt(0.4, 1.5));
        assertEquals(-0.45, ways.get(0).x, 1.0E-9);
        assertEquals(0, ways.get(0).z);
        assertEquals(0.65, ways.get(1).x, 1.0E-9);
    }

    // endregion
    // region Naming an obstacle

    @Test
    void theFirstOneOnTheWay() {
        List<StopPoint> way = Arrays
            .asList(stopPoint(0, 0, 0, UP), stopPoint(1, 0, 0, UP), stopPoint(2, 0, 0, UP), stopPoint(3, 0, 0, UP));
        BlockPos first = new BlockPos(2, 1, 0);
        List<BlockPos> blocked = Arrays.asList(first, new BlockPos(3, 1, 0));
        assertEquals(
            first,
            Calling.firstObstacle(way, (from, to) -> blocked.contains(to.inFront()) ? to.inFront() : null));
        assertNull(Calling.firstObstacle(way, (from, to) -> null));
        // It is already there
        assertNull(Calling.firstObstacle(Collections.singletonList(way.get(0)), (from, to) -> to.inFront()));
    }

    // endregion
    // region Getting off

    private static ForgeDirection side(ForgeDirection facing, ForgeDirection... free) {
        EnumSet<ForgeDirection> sides = EnumSet.noneOf(ForgeDirection.class);
        Collections.addAll(sides, free);
        return Dismount.side(facing, sides::contains);
    }

    @Test
    void whereTheRiderLooks() {
        assertEquals(NORTH, side(NORTH, NORTH, EAST, SOUTH, WEST));
        assertEquals(EAST, side(NORTH, EAST, SOUTH, WEST));
        assertEquals(WEST, side(NORTH, SOUTH, WEST));
        assertEquals(SOUTH, side(NORTH, SOUTH));
        assertEquals(NORTH, side(WEST, NORTH, SOUTH));
    }

    /** Then they stay on the plate. */
    @Test
    void nothingFree() {
        assertEquals(UNKNOWN, side(NORTH));
    }

    // endregion
}
