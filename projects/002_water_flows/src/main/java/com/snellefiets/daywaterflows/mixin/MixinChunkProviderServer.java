package com.snellefiets.daywaterflows.mixin;

import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.snellefiets.daywaterflows.displacement.CurrentAction;

@Mixin(ChunkProviderServer.class)
abstract class MixinChunkProviderServer {

    @Shadow
    public WorldServer worldObj;

    /**
     * Everything that Minecraft and other mods build while generating passes through here, see
     * {@link CurrentAction#WORLD_GENERATION}.
     */
    @WrapMethod(method = "populate")
    private void daywaterflows$worldGenerates(IChunkProvider source, int chunkX, int chunkZ, Operation<Void> generate) {
        CurrentAction.WORLD_GENERATION.begin(worldObj);
        try {
            generate.call(source, chunkX, chunkZ);
        } finally {
            CurrentAction.WORLD_GENERATION.end(worldObj);
        }
    }
}
