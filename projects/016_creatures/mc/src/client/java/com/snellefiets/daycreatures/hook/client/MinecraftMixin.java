package com.snellefiets.daycreatures.hook.client;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.snellefiets.daycreatures.client.VoiceBox;

/** Time passes for the player who listens. */
@Mixin(Minecraft.class)
abstract class MinecraftMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void afterTick(CallbackInfo info) {
        VoiceBox.tick();
    }
}
