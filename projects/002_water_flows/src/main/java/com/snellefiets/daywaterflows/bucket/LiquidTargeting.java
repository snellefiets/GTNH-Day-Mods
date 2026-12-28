package com.snellefiets.daywaterflows.bucket;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.IRuleWorld;

/** Minecraft aims right through partial blocks. Here they count, as high as the liquid in them stands. */
public final class LiquidTargeting {

    private static final double REACH = 5;

    private LiquidTargeting() {}

    /**
     * Runs the same on both sides.
     *
     * @param behind what Minecraft hits, or {@code null}
     * @return the first partial block in view, or {@code null} if something else comes before it
     */
    public static MovingObjectPosition findPartial(World world, EntityPlayer player, MovingObjectPosition behind) {
        Vec3 eye = eye(world, player);
        Vec3 end = end(player, eye);
        MovingObjectPosition nearest = behind;
        // All blocks between start and end, that is a few hundred at most
        for (int y = lower(eye.yCoord, end.yCoord); y <= upper(eye.yCoord, end.yCoord); y++) {
            for (int z = lower(eye.zCoord, end.zCoord); z <= upper(eye.zCoord, end.zCoord); z++) {
                for (int x = lower(eye.xCoord, end.xCoord); x <= upper(eye.xCoord, end.xCoord); x++) {
                    nearest = nearer(eye, nearest, hit(world, x, y, z, eye, end));
                }
            }
        }
        return nearest == behind ? null : nearest;
    }

    /** Where the line of sight enters the liquid in this block. {@code null} if it does not, or if it is full. */
    private static MovingObjectPosition hit(World world, int x, int y, int z, Vec3 eye, Vec3 end) {
        double height = height(world, x, y, z);
        if (height == 0) {
            return null;
        }
        MovingObjectPosition hit = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + height, z + 1)
            .calculateIntercept(eye, end);
        return hit == null ? null : new MovingObjectPosition(x, y, z, hit.sideHit, hit.hitVec);
    }

    /** At the same distance the first one counts. Either can be {@code null}. */
    private static MovingObjectPosition nearer(Vec3 eye, MovingObjectPosition first, MovingObjectPosition second) {
        if (first == null || second == null) {
            return first == null ? second : first;
        }
        return eye.squareDistanceTo(second.hitVec) < eye.squareDistanceTo(first.hitVec) ? second : first;
    }

    /** What a full bucket hits. Liquid does not count for it. {@code null} if nothing is within reach. */
    static MovingObjectPosition solidBlock(World world, EntityPlayer player) {
        Vec3 eye = eye(world, player);
        return world.func_147447_a(eye, end(player, eye), false, true, false);
    }

    // Eye and end exactly like Minecraft in Item.getMovingObjectPositionFromPlayer

    private static Vec3 eye(World world, EntityPlayer player) {
        double height = player.getEyeHeight() - (world.isRemote ? player.getDefaultEyeHeight() : 0);
        return Vec3.createVectorHelper(player.posX, player.posY + height, player.posZ);
    }

    private static Vec3 end(EntityPlayer player, Vec3 eye) {
        double distance = player instanceof EntityPlayerMP mp ? mp.theItemInWorldManager.getBlockReachDistance()
            : REACH;
        Vec3 look = player.getLook(1);
        return eye.addVector(look.xCoord * distance, look.yCoord * distance, look.zCoord * distance);
    }

    private static int lower(double a, double b) {
        return MathHelper.floor_double(Math.min(a, b));
    }

    private static int upper(double a, double b) {
        return MathHelper.floor_double(Math.max(a, b));
    }

    /** This is how high the liquid stands in this block. 0 if it is not a partial one. */
    private static double height(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        FlowingLiquid liquid = FlowingLiquids.of(block);
        int steps = liquid == null ? IRuleWorld.FULL : FlowingLiquid.steps(world.getBlockMetadata(x, y, z));
        if (steps == IRuleWorld.FULL) {
            return 0;
        }
        return FlowingLiquids.of(world.getBlock(x, y + 1, z)) == liquid ? 1 : (double) steps / IRuleWorld.FULL;
    }
}
