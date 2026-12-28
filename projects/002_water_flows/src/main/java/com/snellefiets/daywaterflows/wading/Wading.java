package com.snellefiets.daywaterflows.wading;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

/** Who wades through shallow liquid right now instead of swimming. */
public final class Wading {

    /** Minecraft looks for water only in the middle of the body, this much away from head and feet. */
    private static final double HEAD_AND_FEET = 0.4;
    private static final double EDGE = 0.001;
    /** How hard Minecraft lets everyone push in water. */
    private static final float WATER_ACCELERATION = 0.02F;
    private static final float WATER_ACCELERATION_NEW_AI = 0.04F;

    private Wading() {}

    public static boolean isWading(EntityLivingBase entity) {
        return entity.isInWater() && LiquidFlow.isHere(entity.worldObj)
            && !isFlying(entity)
            && !isFish(entity)
            && WadingRule.isShallow(fullestSteps(entity));
    }

    private static boolean isFlying(EntityLivingBase entity) {
        return entity instanceof EntityPlayer player && player.capabilities.isFlying;
    }

    /** The undead do not need air either, but they walk. */
    private static boolean isFish(EntityLivingBase entity) {
        return entity instanceof EntityWaterMob
            || entity.canBreatheUnderwater() && entity.getCreatureAttribute() != EnumCreatureAttribute.UNDEAD;
    }

    /**
     * Only for someone who is wading.
     *
     * @param onLand what Minecraft would use here without the liquid
     */
    public static float acceleration(EntityLivingBase entity, float onLand, boolean hasNewAi) {
        float inWater = WadingRule
            .topSpeed(hasNewAi ? WATER_ACCELERATION_NEW_AI : WATER_ACCELERATION, WadingRule.WATER_FRICTION);
        int steps = fullestSteps(entity);
        if (entity.onGround) {
            float walking = WadingRule.topSpeed(entity.getAIMoveSpeed(), WadingRule.GROUND_FRICTION);
            return WadingRule.acceleration(WadingRule.speed(steps, walking, inWater), WadingRule.WATER_FRICTION);
        }
        float jumping = WadingRule.topSpeed(onLand, WadingRule.AIR_FRICTION);
        return WadingRule.acceleration(WadingRule.speed(steps, jumping, inWater), WadingRule.AIR_FRICTION);
    }

    /** The fullest block the body touches counts. Water that does not flow is always full. */
    private static int fullestSteps(Entity entity) {
        AxisAlignedBB body = entity.boundingBox.expand(-EDGE, -HEAD_AND_FEET - EDGE, -EDGE);
        int fullest = 0;
        for (int x = MathHelper.floor_double(body.minX); x <= MathHelper.floor_double(body.maxX); x++) {
            for (int z = MathHelper.floor_double(body.minZ); z <= MathHelper.floor_double(body.maxZ); z++) {
                fullest = Math.max(fullest, fullestSteps(entity.worldObj, x, z, body));
            }
        }
        return fullest;
    }

    private static int fullestSteps(World world, int x, int z, AxisAlignedBB body) {
        int fullest = 0;
        for (int y = MathHelper.floor_double(body.minY); y <= MathHelper.floor_double(body.maxY); y++) {
            fullest = Math.max(fullest, steps(world, x, y, z));
        }
        return fullest;
    }

    private static int steps(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (block.getMaterial() != Material.water) {
            return 0;
        }
        return FlowingLiquids.of(block) == null ? IRuleWorld.FULL
            : FlowingLiquid.steps(world.getBlockMetadata(x, y, z));
    }
}
