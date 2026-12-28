package com.snellefiets.daywaterflows.mixin;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.FluidStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.snellefiets.daywaterflows.compat.DrillCarts;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

@Mixin(BlockFluidClassic.class)
abstract class MixinBlockFluidClassic {

    /**
     * Forge's own flowing is in here. Nothing is woken by it: Minecraft also ticks these blocks at random, and then
     * they would never come to rest.
     */
    @Inject(method = "updateTick", at = @At("HEAD"), cancellable = true)
    private void daywaterflows$notHere(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (LiquidFlow.of(world) != null && FlowingLiquids.of((Block) (Object) this) != null) {
            ci.cancel();
        }
    }

    @WrapMethod(method = "drain", remap = false)
    private FluidStack daywaterflows$forDrainer(World world, int x, int y, int z, boolean doDrain,
        Operation<FluidStack> forge) {
        FluidStack amount = DrillCarts.forDrainer(world, (Block) (Object) this);
        return amount == null ? forge.call(world, x, y, z, doDrain) : amount;
    }
}
