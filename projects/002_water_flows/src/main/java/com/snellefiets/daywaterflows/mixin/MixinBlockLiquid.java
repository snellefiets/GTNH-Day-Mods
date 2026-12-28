package com.snellefiets.daywaterflows.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.snellefiets.daywaterflows.compat.DrillView;
import com.snellefiets.daywaterflows.display.FlowDirection;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidConversion;
import com.snellefiets.daywaterflows.flow.LiquidFlow;
import com.snellefiets.daywaterflows.overworld.Overworld;

/** Applies to still and flowing water and to lava. */
@Mixin(BlockLiquid.class)
abstract class MixinBlockLiquid extends Block {

    private MixinBlockLiquid(Material material) {
        super(material);
    }

    @Inject(method = "onBlockAdded", at = @At("HEAD"))
    private void daywaterflows$placed(World world, int x, int y, int z, CallbackInfo ci) {
        Overworld overworld = Overworld.of(world);
        if (overworld != null) {
            overworld.replacement.placed(x, y, z, this);
        }
    }

    /** Everyone who replaces liquid with something else passes through here. Minecraft itself does nothing here. */
    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int metadata) {
        super.breakBlock(world, x, y, z, block, metadata);
        Overworld overworld = Overworld.of(world);
        if (overworld != null) {
            overworld.replacement.replaced(x, y, z, this, metadata);
        }
    }

    /** These questions come from Forge, and liquid always answers no otherwise. */
    @Override
    public boolean isAir(IBlockAccess world, int x, int y, int z) {
        return super.isAir(world, x, y, z) || DrillView.isAir(world, this);
    }

    /**
     * Something has changed next to it. Only flowing water arrives here, for example from a village well, still water
     * has its own version.
     */
    @Inject(method = "onNeighborBlockChange", at = @At("HEAD"))
    private void daywaterflows$wakeFlowingToo(World world, int x, int y, int z, Block neighbor, CallbackInfo ci) {
        LiquidFlow flow = LiquidFlow.of(world);
        if (flow != null && FlowingLiquids.of(this) != null) {
            flow.waker.wake(x, y, z);
        }
    }

    /** Lava touches water. Shortly before the fizzing it is certain whether it has turned into stone. */
    @Inject(
        method = "func_149805_n",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockLiquid;func_149799_m(Lnet/minecraft/world/World;III)V"))
    private void daywaterflows$evaporate(World world, int x, int y, int z, CallbackInfo ci) {
        LiquidConversion.lavaHissed(world, x, y, z);
    }

    /** This makes the moving picture, its rotation and the pushing of everything that swims in it. */
    @Inject(method = "getFlowVector", at = @At("HEAD"), cancellable = true)
    private void daywaterflows$flowVector(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Vec3> cir) {
        Vec3 direction = FlowDirection.direction(world, x, y, z, this);
        if (direction != null) {
            cir.setReturnValue(direction);
        }
    }
}
