package com.snellefiets.daywaterflows.display;

import net.minecraft.block.Block;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.config.FlowConfig;
import com.snellefiets.daywaterflows.flow.FlowWorld;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.LiquidFlow;
import com.snellefiets.daywaterflows.flow.Sides;

/**
 * Which way does it flow here? From this Minecraft makes the moving picture and the pushing. It only flows where, by
 * the {@link com.snellefiets.daywaterflows.flow.FlowRules}, something is really about to flow.
 * <p>
 * Remembers nothing, because several threads ask at the same time while drawing.
 */
public final class FlowDirection {

    /** Steps at a place, or {@link IRuleWorld#WALL}. */
    interface Levels {

        int level(int x, int y, int z);
    }

    private FlowDirection() {}

    /** @return {@code null} if Minecraft's rules apply here */
    public static Vec3 direction(IBlockAccess world, int x, int y, int z, Block block) {
        FlowingLiquid liquid = FlowingLiquids.of(block);
        // Carpenter's Blocks also asks for its slopes in the water, there is none at all there
        if (liquid == null || !isHere(world) || !liquid.is(world.getBlock(x, y, z))) {
            return null;
        }
        int[] direction = direction(
            (thereX, thereY, thereZ) -> level(world, thereX, thereY, thereZ, liquid),
            x,
            y,
            z,
            FlowConfig.minDifference);
        return Vec3.createVectorHelper(direction[0], 0, direction[1])
            .normalize();
    }

    /** While drawing there is only a part of the world, which does not know its dimension. */
    private static boolean isHere(IBlockAccess world) {
        return world instanceof World fullWorld ? LiquidFlow.isHere(fullWorld)
            : DayWaterFlows.proxy.isClientWhereItFlows();
    }

    private static int level(IBlockAccess world, int x, int y, int z, FlowingLiquid liquid) {
        return y < 0 ? IRuleWorld.WALL
            : FlowWorld.level(liquid, world.getBlock(x, y, z), world.getBlockMetadata(x, y, z));
    }

    /** @return x and z of the direction, of any length. Both 0 means: it stands still */
    static int[] direction(Levels world, int x, int y, int z, int minDifference) {
        int here = world.level(x, y, z);
        int[] sum = { 0, 0 };
        for (int side = 0; side < Sides.COUNT; side++) {
            int thereX = x + Sides.DX[side];
            int thereZ = z + Sides.DZ[side];
            int there = world.level(thereX, y, thereZ);
            int force = there == IRuleWorld.WALL || Math.abs(here - there) < minDifference ? 0 : here - there;
            if (there == 0) {
                int below = world.level(thereX, y - 1, thereZ);
                // It can fall down here. That pulls in even the last step
                force = below == IRuleWorld.WALL || below == IRuleWorld.FULL ? force : here + IRuleWorld.FULL - below;
            }
            sum[0] += Sides.DX[side] * force;
            sum[1] += Sides.DZ[side] * force;
        }
        return sum;
    }
}
