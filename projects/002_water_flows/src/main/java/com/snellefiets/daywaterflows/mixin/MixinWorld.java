package com.snellefiets.daywaterflows.mixin;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.snellefiets.daywaterflows.compat.BubbleColumns;
import com.snellefiets.daywaterflows.compat.DrillCarts;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

@Mixin(World.class)
abstract class MixinWorld {

    /** Afterwards the water would already be replaced, and Et Futurum does not report it anywhere. */
    @Inject(method = "setBlock(IIILnet/minecraft/block/Block;II)Z", at = @At("HEAD"), cancellable = true)
    private void daywaterflows$noBubbleColumn(int x, int y, int z, Block newBlock, int metadata, int flags,
        CallbackInfoReturnable<Boolean> cir) {
        if (BubbleColumns.isForbidden((World) (Object) this, x, y, z, newBlock, metadata)) {
            cir.setReturnValue(false);
        }
    }

    /** The whole game asks here. So first only a comparison, and nothing that needs memory at every call. */
    @ModifyReturnValue(method = "getBlock(III)Lnet/minecraft/block/Block;", at = @At("RETURN"))
    private Block daywaterflows$drillCartView(Block block) {
        World world = (World) (Object) this;
        return DrillCarts.isActing(world) ? DrillCarts.sees(world, block) : block;
    }

    @Inject(method = "updateEntityWithOptionalForce", at = @At("RETURN"))
    private void daywaterflows$cartIsDone(Entity entity, boolean force, CallbackInfo ci) {
        DrillCarts.done((World) (Object) this);
    }

    /** Forge calls this after every changed block. If the neighbors do not hear about it, the mod tells them. */
    @Inject(method = "markAndNotifyBlock", at = @At("HEAD"), remap = false)
    private void daywaterflows$wakeAnyway(int x, int y, int z, Chunk chunk, Block oldBlock, Block newBlock, int flags,
        CallbackInfo ci) {
        daywaterflows$changed(x, y, z, flags);
    }

    /** Trapdoors and gates open without telling anyone, and Forge does not report it either. */
    @Inject(method = "setBlockMetadataWithNotify", at = @At("RETURN"))
    private void daywaterflows$wakeAtGate(int x, int y, int z, int metadata, int flags,
        CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) {
            daywaterflows$changed(x, y, z, flags);
        }
    }

    @Unique
    private void daywaterflows$changed(int x, int y, int z, int flags) {
        // Only with the 1 Minecraft tells the neighbors itself
        LiquidFlow flow = (flags & 1) == 0 ? LiquidFlow.of((World) (Object) this) : null;
        if (flow != null) {
            flow.waker.changedSilently(x, y, z);
        }
    }
}
