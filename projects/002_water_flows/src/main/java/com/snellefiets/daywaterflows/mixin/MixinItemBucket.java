package com.snellefiets.daywaterflows.mixin;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.snellefiets.daywaterflows.bucket.BucketHandler;
import com.snellefiets.daywaterflows.bucket.LiquidTargeting;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

/** The clay buckets from IguanaTweaks pass through here too, they are a subclass of it. */
@Mixin(ItemBucket.class)
abstract class MixinItemBucket extends Item {

    /** What is in it. Air means: it is empty. */
    @Shadow
    private Block isFull;

    /**
     * An empty bucket can also click partial blocks. The client does not guess, otherwise it would take away the block
     * behind for a moment. One tick later the server tells it what has happened.
     */
    @WrapMethod(method = "onItemRightClick")
    private ItemStack daywaterflows$fill(ItemStack stack, World world, EntityPlayer player,
        Operation<ItemStack> minecraft) {
        MovingObjectPosition target = isFull != Blocks.air || !LiquidFlow.isHere(world) ? null
            : LiquidTargeting.findPartial(world, player, getMovingObjectPositionFromPlayer(world, player, true));
        if (target == null) {
            return minecraft.call(stack, world, player);
        }
        ItemStack full = BucketHandler
            .fill(world, target.blockX, target.blockY, target.blockZ, () -> minecraft.call(stack, world, player));
        return full == null ? stack : full;
    }

    /**
     * Players, dispensers and some devices empty buckets through this. If the same is already there, everything gets
     * lost otherwise.
     */
    @Inject(method = "tryPlaceContainedLiquid", at = @At("HEAD"), cancellable = true)
    private void daywaterflows$empty(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (BucketHandler.isSameLiquid(world, x, y, z, isFull)) {
            cir.setReturnValue(BucketHandler.empty(world, x, y, z, isFull));
        }
    }
}
