package com.snellefiets.daywaterflows.mixin;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.snellefiets.daywaterflows.compat.DrillCarts;
import com.snellefiets.daywaterflows.compat.DrillView;
import com.snellefiets.daywaterflows.display.FlowDirection;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidFlow;
import com.snellefiets.daywaterflows.overworld.Overworld;

/** The liquids of other mods, here the creosote. The same places as in {@link MixinBlockLiquid}. */
@Mixin(BlockFluidBase.class)
abstract class MixinBlockFluidBase extends Block {

    private MixinBlockFluidBase(Material material) {
        super(material);
    }

    /** Forge schedules a tick here, in which the block then flows. In the Overworld the mod calculates instead. */
    @Inject(method = "onBlockAdded", at = @At("HEAD"), cancellable = true)
    private void daywaterflows$placed(World world, int x, int y, int z, CallbackInfo ci) {
        Overworld overworld = Overworld.of(world);
        if (overworld != null && FlowingLiquids.of(this) != null) {
            overworld.replacement.placed(x, y, z, this);
            ci.cancel();
        }
    }

    @Inject(method = "onNeighborBlockChange", at = @At("HEAD"), cancellable = true)
    private void daywaterflows$wakeInstead(World world, int x, int y, int z, Block neighbor, CallbackInfo ci) {
        LiquidFlow flow = LiquidFlow.of(world);
        if (flow != null && FlowingLiquids.of(this) != null) {
            flow.waker.wake(x, y, z);
            ci.cancel();
        }
    }

    /** Forge itself does nothing here. */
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

    /** Below 0 means: cannot be broken. */
    @Override
    public float getBlockHardness(World world, int x, int y, int z) {
        return DrillCarts.isUnbreakable(world, this) ? -1 : super.getBlockHardness(world, x, y, z);
    }

    /** This makes the moving picture, its rotation and the pushing of everything that swims in it. */
    @Inject(method = "getFlowVector", at = @At("HEAD"), cancellable = true, remap = false)
    private void daywaterflows$flowVector(IBlockAccess world, int x, int y, int z, CallbackInfoReturnable<Vec3> cir) {
        Vec3 direction = FlowDirection.direction(world, x, y, z, this);
        if (direction != null) {
            cir.setReturnValue(direction);
        }
    }
}
