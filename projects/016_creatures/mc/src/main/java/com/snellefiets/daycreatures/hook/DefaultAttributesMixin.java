package com.snellefiets.daycreatures.hook;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.snellefiets.daycreatures.DayCreaturesEntities;

/** How healthy and how fast our animals are. */
@Mixin(DefaultAttributes.class)
abstract class DefaultAttributesMixin {

    @Inject(method = "getSupplier", at = @At("HEAD"), cancellable = true)
    private static void ofOurs(EntityType<? extends LivingEntity> type,
        CallbackInfoReturnable<AttributeSupplier> info) {
        AttributeSupplier ours = DayCreaturesEntities.attributes(type);
        if (ours != null) info.setReturnValue(ours);
    }

    @Inject(method = "hasSupplier", at = @At("HEAD"), cancellable = true)
    private static void knowsOurs(EntityType<?> type, CallbackInfoReturnable<Boolean> info) {
        if (DayCreaturesEntities.attributes(type) != null) info.setReturnValue(true);
    }
}
