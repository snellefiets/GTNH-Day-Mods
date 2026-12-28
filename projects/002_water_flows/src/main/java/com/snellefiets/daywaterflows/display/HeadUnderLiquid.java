package com.snellefiets.daywaterflows.display;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

/**
 * Is the head under water? Forge takes every block of water for full, no matter how little is in it. Here it counts how
 * full the block around the head is: over half it is under water, otherwise there is air to breathe and a clear view.
 */
public final class HeadUnderLiquid {

    private HeadUnderLiquid() {}

    /**
     * Air, bubbles, damage and the blue picture in front of the eyes depend on this.
     *
     * @param otherwise the answer of Minecraft, for everything that is none of our business
     */
    public static boolean isInside(Entity entity, Material material, boolean otherwise) {
        if (material != Material.water || !(entity instanceof EntityLivingBase)
            || ((EntityLivingBase) entity).canBreatheUnderwater()) {
            return otherwise;
        }
        World world = entity.worldObj;
        int x = MathHelper.floor_double(entity.posX);
        int y = MathHelper.floor_double(entity.posY + entity.getEyeHeight());
        int z = MathHelper.floor_double(entity.posZ);
        FlowingLiquid liquid = liquid(world, x, y, z);
        if (liquid == null || liquid.still.getMaterial() != material) {
            return otherwise;
        }
        return FlowingLiquid.coversHead(world.getBlockMetadata(x, y, z));
    }

    /**
     * Fog, its color and the field of view depend on this.
     *
     * @param otherwise the answer of Minecraft
     * @return what the eyes are in. Air if they look out of the liquid
     */
    public static Block seen(World world, double eyeX, double eyeY, double eyeZ, Block otherwise) {
        int x = MathHelper.floor_double(eyeX);
        int y = MathHelper.floor_double(eyeY);
        int z = MathHelper.floor_double(eyeZ);
        if (liquid(world, x, y, z) == null) {
            return otherwise;
        }
        return FlowingLiquid.coversHead(world.getBlockMetadata(x, y, z)) ? world.getBlock(x, y, z) : Blocks.air;
    }

    private static FlowingLiquid liquid(World world, int x, int y, int z) {
        FlowingLiquid liquid = world == null ? null : FlowingLiquids.of(world.getBlock(x, y, z));
        return liquid != null && LiquidFlow.isHere(world) ? liquid : null;
    }
}
