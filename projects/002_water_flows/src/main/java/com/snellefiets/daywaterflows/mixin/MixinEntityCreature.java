package com.snellefiets.daywaterflows.mixin;

import net.minecraft.entity.EntityCreature;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.snellefiets.daywaterflows.wading.Wading;

/** The same as {@link MixinEntityAISwimming} in the old AI, for those with a path. */
@Mixin(EntityCreature.class)
abstract class MixinEntityCreature {

    @ModifyExpressionValue(
        method = "updateEntityActionState",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityCreature;isInWater()Z"))
    private boolean daywaterflows$hasToSwim(boolean isInWater) {
        return isInWater && !Wading.isWading((EntityCreature) (Object) this);
    }
}
