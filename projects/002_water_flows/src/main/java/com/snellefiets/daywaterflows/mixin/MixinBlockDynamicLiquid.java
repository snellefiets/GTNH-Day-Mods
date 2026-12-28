package com.snellefiets.daywaterflows.mixin;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidConversion;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

/** Flowing water and flowing lava. */
@Mixin(BlockDynamicLiquid.class)
abstract class MixinBlockDynamicLiquid extends BlockLiquid {

    private MixinBlockDynamicLiquid(Material material) {
        super(material);
    }

    /** Minecraft's own flowing is in here. In the Overworld the mod calculates instead. */
    @Inject(method = "updateTick", at = @At("HEAD"), cancellable = true)
    private void daywaterflows$wakeInstead(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        LiquidFlow flow = LiquidFlow.of(world);
        if (flow != null && FlowingLiquids.of((Block) this) != null) {
            flow.waker.wake(x, y, z);
            ci.cancel();
        }
    }

    /**
     * Lava falls onto water. Minecraft places the stone like anyone else places a block, and the water would give way.
     */
    @Inject(
        method = "updateTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlock(IIILnet/minecraft/block/Block;)Z"),
        cancellable = true)
    private void daywaterflows$stone(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        if (LiquidConversion.lavaMeets(world, x, y - 1, z, Blocks.stone)) {
            func_149799_m(world, x, y - 1, z);
            ci.cancel();
        }
    }

    /** Lava flows sideways. If it hits water, that turns into cobblestone instead of just being overwritten. */
    @Inject(method = "func_149813_h", at = @At("HEAD"), cancellable = true)
    private void daywaterflows$cobblestone(World world, int x, int y, int z, int metadata, CallbackInfo ci) {
        if (blockMaterial == Material.lava && LiquidConversion.lavaMeets(world, x, y, z, Blocks.cobblestone)) {
            func_149799_m(world, x, y, z);
            ci.cancel();
        }
    }
}
