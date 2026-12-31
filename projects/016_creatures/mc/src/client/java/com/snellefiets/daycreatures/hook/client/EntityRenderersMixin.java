package com.snellefiets.daycreatures.hook.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.WritableRegistry;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.snellefiets.daycreatures.client.Renderers;

/** Minecraft collects who draws which creature. */
@Mixin(EntityRenderers.class)
abstract class EntityRenderersMixin {

    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void addOurs(WritableRegistry<EntityRendererProvider<?>> known, CallbackInfo info) {
        Renderers.addTo(known);
    }
}
