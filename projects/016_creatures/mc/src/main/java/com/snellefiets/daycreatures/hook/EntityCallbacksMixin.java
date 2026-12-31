package com.snellefiets.daycreatures.hook;

import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.snellefiets.daycreatures.arrive.WorldTicker;

/** Nobody is near any more, and a chunk goes to sleep with everybody in it. */
@Mixin(targets = "net.minecraft.server.level.ServerLevel$EntityCallbacks")
abstract class EntityCallbacksMixin {

    @Inject(method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"))
    private void whenItSleeps(Entity entity, CallbackInfo info) {
        WorldTicker.sleeps(entity);
    }
}
