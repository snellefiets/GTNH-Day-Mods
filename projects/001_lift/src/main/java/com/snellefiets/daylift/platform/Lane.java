package com.snellefiets.daylift.platform;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.ride.Journey;
import com.snellefiets.daylift.ride.Pose;
import com.snellefiets.daylift.ride.Step;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.Chunks;
import com.snellefiets.daylift.track.StopPoint;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackPart;
import com.snellefiets.daylift.track.WorldView;

/** Checks whether a platform can go on, and pushes aside whoever is in the way. */
final class Lane {

    /** From the middle of the lane to where the margin begins. */
    private static final double HALF_WIDTH = 0.5 - Sidestep.MARGIN;
    /** Whoever has their feet this close to the moving plate is just landing on it. */
    private static final double LANDING = 0.5;

    /** From this many blocks away it pushes, checked in these steps. */
    private static final double PUSH_FROM = 2.0;
    private static final double PUSH_STEP = 0.5;
    /** Blocks per tick to the side. */
    private static final double PUSH_SPEED = 0.4;

    private Lane() {}

    // region Blocks

    static boolean isLoaded(World world, StopPoint stopPoint) {
        return Chunks.isLoaded(world, stopPoint.rail) && Chunks.isLoaded(world, stopPoint.inFront());
    }

    /** What is not loaded counts as there. */
    static boolean isRailThere(World world, StopPoint stopPoint) {
        if (!isLoaded(world, stopPoint)) return true;
        TrackPart part = WorldView.partAt(world, stopPoint.rail);
        return part != null && part.hasStopPoint(stopPoint.face);
    }

    /** Does a rail really lead here, and is there room for platform and rider? */
    static boolean isFree(World world, StopPoint from, StopPoint to) {
        return isConnected(world, from, to) && obstacle(world, from, to) == null;
    }

    /** What is not loaded counts as connected. */
    static boolean isConnected(World world, StopPoint from, StopPoint to) {
        if (!isLoaded(world, from) || !isLoaded(world, to)) return true;
        StopPoint neighbor = Track.neighbor(pos -> WorldView.partAt(world, pos), from, Step.direction(from, to));
        return to.equals(neighbor);
    }

    /** The block that is in the way on this step, null if everything is free. */
    static BlockPos obstacle(World world, StopPoint from, StopPoint to) {
        // Around the outside of the edge it also passes diagonally in front of it
        if (Step.isOuter(from, to)) {
            BlockPos diagonal = from.inFront()
                .plus(to.face);
            BlockPos occupied = occupied(world, diagonal);
            if (occupied != null) return occupied;
        }
        return occupied(world, to.inFront());
    }

    private static BlockPos occupied(World world, BlockPos pos) {
        if (!WorldView.isFree(world, pos)) return pos;
        BlockPos above = pos.plus(ForgeDirection.UP);
        return WorldView.isFree(world, above) ? null : above;
    }

    // endregion
    // region Creatures

    /**
     * Is there a creature in the piece up to the next position? The rider does not count, and neither does what is
     * already standing on the plate.
     */
    static boolean isCreatureInTheWay(EntityPlatform platform, Pose here, Pose there) {
        return there.y != here.y && isAnyoneAboveOrBelow(platform, here, there)
            || isHorizontal(here, there) && !inFront(platform, here, there).isEmpty();
    }

    private static boolean isHorizontal(Pose here, Pose there) {
        return here.x != there.x || here.z != there.z;
    }

    private static boolean isAnyoneAboveOrBelow(EntityPlatform platform, Pose here, Pose there) {
        boolean up = there.y > here.y;
        double from = up ? here.y + platform.heightWithRider() : there.y;
        double distance = Math.abs(there.y - here.y);
        return others(platform, middle(here, from, from + distance)).stream()
            .anyMatch(
                entity -> !up || platform.plate()
                    .isBelow(entity));
    }

    /** Those who are there, but not yet where the platform is now. */
    private static List<EntityLivingBase> inFront(EntityPlatform platform, Pose here, Pose there) {
        AxisAlignedBB now = whole(platform, here);
        List<EntityLivingBase> entities = others(platform, whole(platform, there));
        entities.removeIf(entity -> entity.boundingBox.intersectsWith(now));
        return entities;
    }

    private static List<EntityLivingBase> others(EntityPlatform platform, AxisAlignedBB box) {
        List<EntityLivingBase> entities = platform.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box);
        entities.removeIf(entity -> entity == platform.riddenByEntity || !entity.isEntityAlive());
        return entities;
    }

    /**
     * On horizontal pieces, pushes whoever stands there out of the way, crosswise to the ride and without damage. If
     * there is no room on either side, they stay there and the platform waits.
     */
    static void pushAside(EntityPlatform platform, Journey journey) {
        double way = journey.target() - journey.position();
        double reach = Math.min(PUSH_FROM, Math.abs(way));
        Pose now = journey.pose();
        Pose here = now;
        for (double ahead = PUSH_STEP; ahead < reach + PUSH_STEP; ahead += PUSH_STEP) {
            Pose there = journey.poseAt(journey.position() + Math.signum(way) * Math.min(ahead, reach));
            if (isHorizontal(here, there)) {
                for (EntityLivingBase entity : inFront(platform, now, there)) push(entity, here, there);
            }
            here = there;
        }
    }

    private static void push(EntityLivingBase entity, Pose from, Pose to) {
        for (Sidestep step : Sidestep.shortestFirst(from, to, entity.boundingBox)) {
            AxisAlignedBB room = entity.boundingBox.getOffsetBoundingBox(step.x, 0, step.z);
            boolean hasRoom = entity.worldObj.getCollidingBoundingBoxes(entity, room)
                .isEmpty();
            if (!hasRoom) continue;
            entity.motionX = Math.signum(step.x) * PUSH_SPEED;
            entity.motionZ = Math.signum(step.z) * PUSH_SPEED;
            entity.velocityChanged = true;
            return;
        }
    }

    /** Is the player just falling or jumping onto the moving platform? */
    static boolean isLanding(EntityPlatform platform, Pose here, EntityPlayerMP player) {
        double plate = platform.plate()
            .upperEdge();
        return Math.abs(player.boundingBox.minY - plate) <= LANDING
            && player.boundingBox.intersectsWith(middle(here, plate - LANDING, plate + LANDING));
    }

    /** Cart and rider, without the margin. */
    private static AxisAlignedBB whole(EntityPlatform platform, Pose pose) {
        return middle(pose, pose.y + Plate.SAME_HEIGHT, pose.y + platform.heightWithRider());
    }

    /** The part of the lane that nobody reaches into from the edge. */
    private static AxisAlignedBB middle(Pose pose, double bottom, double top) {
        return AxisAlignedBB.getBoundingBox(
            pose.x - HALF_WIDTH,
            bottom,
            pose.z - HALF_WIDTH,
            pose.x + HALF_WIDTH,
            top,
            pose.z + HALF_WIDTH);
    }

    // endregion
}
