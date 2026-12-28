package com.snellefiets.daywaterflows.mixin;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.snellefiets.daywaterflows.display.HeadUnderLiquid;

/** Runs only on the client, a few times per frame. */
@Mixin(ActiveRenderInfo.class)
abstract class MixinActiveRenderInfo {

    /** Otherwise the fog would have another limit than the air. */
    @Inject(method = "getBlockAtEntityViewpoint", at = @At("RETURN"), cancellable = true)
    private static void daywaterflows$eyesInLiquid(World world, EntityLivingBase viewer, float partialTicks,
        CallbackInfoReturnable<Block> cir) {
        Vec3 eyes = ActiveRenderInfo.projectViewFromEntity(viewer, partialTicks);
        Block before = cir.getReturnValue();
        Block after = HeadUnderLiquid.seen(world, eyes.xCoord, eyes.yCoord, eyes.zCoord, before);
        if (after != before) {
            cir.setReturnValue(after);
        }
    }
}
