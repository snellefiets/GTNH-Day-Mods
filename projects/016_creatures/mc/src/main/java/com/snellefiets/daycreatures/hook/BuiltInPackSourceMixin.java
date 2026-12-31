package com.snellefiets.daycreatures.hook;

import java.util.function.Consumer;

import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.snellefiets.daycreatures.OurPack;

/** Minecraft looks for pictures, sounds and names. */
@Mixin(BuiltInPackSource.class)
abstract class BuiltInPackSourceMixin {

    @Shadow
    @Final
    private PackType packType;

    @Inject(method = "loadPacks", at = @At("TAIL"))
    private void addOurs(Consumer<Pack> found, CallbackInfo info) {
        if (packType == PackType.CLIENT_RESOURCES) OurPack.addTo(found);
    }
}
