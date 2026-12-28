package com.snellefiets.daywaterflows.mixin;

import net.minecraft.entity.EntityLiving;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.snellefiets.daywaterflows.wading.Wading;

/** The same as {@link MixinEntityAISwimming} in the old AI, for those without a path. */
@Mixin(EntityLiving.class)
abstract class MixinEntityLiving {

    @ModifyExpressionValue(
        method = "updateEntityActionState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;isInWater()Z"))
    private boolean daywaterflows$hasToSwim(boolean isInWater) {
        return isInWater && !Wading.isWading((EntityLiving) (Object) this);
    }
}
