package com.snellefiets.daycreatures.hook;

import java.util.function.BooleanSupplier;

import net.minecraft.server.level.ServerLevel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.snellefiets.daycreatures.arrive.WorldTicker;
import com.snellefiets.daycreatures.bird.BirdTicker;

/** Time passes, and at some point the world is closed. */
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void afterTick(BooleanSupplier hasTime, CallbackInfo info) {
        WorldTicker.tick((ServerLevel) (Object) this);
        BirdTicker.tick((ServerLevel) (Object) this);
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void beforeClosing(CallbackInfo info) {
        WorldTicker.close((ServerLevel) (Object) this);
        BirdTicker.close((ServerLevel) (Object) this);
    }
}
