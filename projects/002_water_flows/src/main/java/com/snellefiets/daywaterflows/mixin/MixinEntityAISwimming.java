package com.snellefiets.daywaterflows.mixin;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAISwimming;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.snellefiets.daywaterflows.wading.Wading;

/** To stay afloat, animals keep pressing jump. In shallow water that would be real jumps without a break. */
@Mixin(EntityAISwimming.class)
abstract class MixinEntityAISwimming {

    @Shadow
    private EntityLiving theEntity;

    @ModifyExpressionValue(
        method = "shouldExecute",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;isInWater()Z"))
    private boolean daywaterflows$hasToSwim(boolean isInWater) {
        return isInWater && !Wading.isWading(theEntity);
    }
}
