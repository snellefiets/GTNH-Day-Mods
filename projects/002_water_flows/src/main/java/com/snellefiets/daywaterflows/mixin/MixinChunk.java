package com.snellefiets.daywaterflows.mixin;

import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.snellefiets.daywaterflows.overworld.Overworld;

@Mixin(Chunk.class)
abstract class MixinChunk {

    /**
     * Whoever only changes the metadata replaces no block, and Minecraft calls nothing in any other place. The device
     * gets the same answer as if what it wanted had already been there.
     */
    @Inject(method = "setBlockMetadata", at = @At("HEAD"), cancellable = true)
    private void daywaterflows$keepsLevel(int x, int y, int z, int metadata, CallbackInfoReturnable<Boolean> cir) {
        Chunk chunk = (Chunk) (Object) this;
        Overworld overworld = Overworld.of(chunk.worldObj);
        if (overworld != null
            && overworld.replacement.keepsLevel((chunk.xPosition << 4) + x, y, (chunk.zPosition << 4) + z, metadata)) {
            cir.setReturnValue(false);
        }
    }
}
