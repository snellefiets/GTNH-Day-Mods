package com.snellefiets.daywaterflows.mixin;

import net.minecraft.entity.EntityLivingBase;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.snellefiets.daywaterflows.wading.Wading;
import com.snellefiets.daywaterflows.wading.WadingRule;

/** Minecraft moves everyone in water with fixed numbers, no matter how little there is. There is no event for it. */
@Mixin(EntityLivingBase.class)
abstract class MixinEntityLivingBase {

    /** The third push is the one on land, before it come water and lava. */
    private static final int PUSH_ON_LAND = 2;
    private static final int PUSH_STRENGTH = 2;
    /** Minecraft reads it once for the push and once for the friction. */
    private static final int SLIPPERINESS_FOR_FRICTION = 1;
    private static final float SLIPPERINESS_TO_FRICTION = 0.91F;

    @Shadow
    protected abstract boolean isAIEnabled();

    /** Once for the jump key, once for the way to move. */
    @ModifyExpressionValue(
        method = { "onLivingUpdate", "moveEntityWithHeading" },
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;isInWater()Z"))
    private boolean daywaterflows$swims(boolean isInWater) {
        return isInWater && !Wading.isWading(self());
    }

    @ModifyArg(
        method = "moveEntityWithHeading",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLivingBase;moveFlying(FFF)V",
            ordinal = PUSH_ON_LAND),
        index = PUSH_STRENGTH)
    private float daywaterflows$pushWhileWading(float onLand) {
        return Wading.isWading(self()) ? Wading.acceleration(self(), onLand, isAIEnabled()) : onLand;
    }

    /** Currents and swimming gear push every tick. With the friction of water they stay as strong as they were. */
    @ModifyExpressionValue(
        method = "moveEntityWithHeading",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/block/Block;slipperiness:F",
            opcode = Opcodes.GETFIELD,
            ordinal = SLIPPERINESS_FOR_FRICTION))
    private float daywaterflows$frictionWhileWading(float slipperiness) {
        return Wading.isWading(self()) ? WadingRule.WATER_FRICTION / SLIPPERINESS_TO_FRICTION : slipperiness;
    }

    private EntityLivingBase self() {
        return (EntityLivingBase) (Object) this;
    }
}
