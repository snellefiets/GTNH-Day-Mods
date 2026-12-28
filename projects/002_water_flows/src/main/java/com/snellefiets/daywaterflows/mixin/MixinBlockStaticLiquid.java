package com.snellefiets.daywaterflows.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStaticLiquid;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

/** Still water and still lava. */
@Mixin(BlockStaticLiquid.class)
abstract class MixinBlockStaticLiquid {

    /** Something has changed next to it. Minecraft would now convert the block into flowing water. */
    @Inject(method = "onNeighborBlockChange", at = @At("HEAD"), cancellable = true)
    private void daywaterflows$wakeInstead(World world, int x, int y, int z, Block neighbor, CallbackInfo ci) {
        LiquidFlow flow = LiquidFlow.of(world);
        if (flow != null && FlowingLiquids.of((Block) (Object) this) != null) {
            flow.waker.wake(x, y, z);
            ci.cancel();
        }
    }
}
