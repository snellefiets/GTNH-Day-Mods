package com.snellefiets.daycreatures.hook;

import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.BuiltinRegistryBuilder;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.snellefiets.daycreatures.DayCreaturesEntities;
import com.snellefiets.daycreatures.DayCreaturesItems;

/** Minecraft has put its own things into its lists and is about to close them. */
@Mixin(BuiltinRegistryBuilder.class)
abstract class BuiltInRegistriesMixin {

    @Shadow
    @Final
    private WritableRegistry<WritableRegistry<?>> registry;

    @Inject(method = "freeze", at = @At("HEAD"))
    private void addOurs(CallbackInfo info) {
        // What a client draws is kept in lists of its own, and they are not meant here
        if (!registry.containsKey(
            BuiltInRegistries.ENTITY_TYPE.key()
                .identifier())) {
            return;
        }
        DayCreaturesEntities.register();
        DayCreaturesItems.register();
    }
}
